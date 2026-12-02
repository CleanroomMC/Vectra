/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.ints.IntSetView;

import java.util.Arrays;
import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Use this {@link IntSet} for membership tests on dense, non-negative IDs. It stores one bit per possible ID
 * through the largest value and iterates in ascending order. Prefer {@link IntHashSet} for sparse, widely spaced IDs.
 *
 * <p>{@link #contains} returns {@code false} for a negative value, and {@link #add} throws for one.
 * {@link #size()} is kept as elements change, so it takes O(1) time.
 *
 * <p>Traversals and the bulk operations stop at the word of the largest element, so a large value that was added and
 * removed does not slow them down. The array keeps its length until {@link #trimToSize()}.
 */
public final class IntBitSet implements IntSet, Trimmable {

    /**
     * Words needed for every non-negative {@code int}.
     */
    private static final int MAX_WORDS = 1 << 25;

    private long[] words;
    private int size;

    /**
     * Every word at or above this index is zero. Removal leaves it alone, so it may sit above the last used word until
     * {@link #lastWord()} or {@link #nextSetBit} lowers it. Readers may lower it at the same time, since each stores a
     * valid bound.
     */
    private int used;

    /**
     * Creates an empty set. The backing array is allocated on the first insertion.
     */
    public IntBitSet() {
        words = SharedArrays.LONGS_0;
    }

    /**
     * Creates an empty set with room for the values {@code [0, bits)} before it grows.
     *
     * @param bits the number of values to hold without growing
     * @throws IllegalArgumentException if {@code bits} is negative
     */
    public IntBitSet(int bits) {
        if (bits < 0) {
            throw new IllegalArgumentException("Negative size: " + bits);
        }
        words = bits == 0 ? SharedArrays.LONGS_0 : new long[((bits - 1) >>> 6) + 1];
    }

    /**
     * Creates a set containing the elements of {@code values}.
     *
     * @param values the collection whose elements to copy
     * @throws IllegalArgumentException if {@code values} contains a negative value
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public IntBitSet(IntCollection values) {
        this();
        addAll(values);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(int value) {
        // A negative value gives a negative word, which fails the unsigned bound
        int word = value >> 6;
        long[] words = this.words;
        return Integer.compareUnsigned(word, words.length) < 0 && (words[word] & 1L << value) != 0;
    }

    /**
     * Adds {@code value}.
     *
     * @param value the element to add
     * @return {@code true} if this set did not already contain {@code value}
     * @throws IllegalArgumentException if {@code value} is negative
     */
    @Override
    public boolean add(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Negative value: " + value);
        }
        int word = value >>> 6;
        if (word >= used) {
            extend(word);
        }
        long w = words[word];
        long bit = 1L << value;
        if ((w & bit) != 0) {
            return false;
        }
        words[word] = w | bit;
        size++;
        return true;
    }

    @Override
    public boolean addAll(IntCollection values) {
        if (!(values instanceof IntBitSet other)) {
            return IntSet.super.addAll(values);
        }
        long[] theirs = other.words;
        int last = other.lastWord();
        if (last >= words.length) {
            words = Arrays.copyOf(words, last + 1);
        }
        for (int i = 0; i <= last; i++) {
            words[i] |= theirs[i];
        }
        used = Math.max(used, last + 1);
        return recount();
    }

    @Override
    public boolean removeValue(int value) {
        if (!contains(value)) {
            return false;
        }
        words[value >>> 6] &= ~(1L << value);
        size--;
        return true;
    }

    @Override
    public boolean removeAll(IntCollection values) {
        if (!(values instanceof IntBitSet other)) {
            return IntSet.super.removeAll(values);
        }
        long[] theirs = other.words;
        for (int i = 0, n = Math.min(used, other.used); i < n; i++) {
            words[i] &= ~theirs[i];
        }
        return recount();
    }

    @Override
    public boolean retainAll(IntCollection values) {
        if (!(values instanceof IntBitSet other)) {
            return IntSet.super.retainAll(values);
        }
        long[] theirs = other.words;
        int n = Math.min(used, other.used);
        for (int i = 0; i < n; i++) {
            words[i] &= theirs[i];
        }
        Arrays.fill(words, n, used, 0);
        used = n;
        return recount();
    }

    /**
     * Returns {@code true} if this set and {@code other} share an element.
     *
     * @param other the set to test against
     * @return {@code true} if the sets intersect
     */
    public boolean intersects(IntBitSet other) {
        long[] words = this.words;
        long[] theirs = other.words;
        for (int i = 0, last = Math.min(lastWord(), other.lastWord()); i <= last; i++) {
            if ((words[i] & theirs[i]) != 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the smallest element at or above {@code from}, or {@code -1} if there is none. A negative {@code from}
     * starts at {@code 0}, so a loop that passes the last element plus one must stop at {@link Integer#MAX_VALUE}.
     *
     * @param from the value to start at
     * @return the next element, or {@code -1}
     */
    public int nextSetBit(int from) {
        if (from < 0) {
            from = 0;
        }
        int first = from >>> 6;
        long[] words = this.words;
        int used = this.used;
        if (first >= used) {
            return -1;
        }
        int word = first;
        long w = words[word] & -1L << from;
        while (w == 0) {
            if (++word == used) {
                if (first + 1 < used) {
                    this.used = first + 1;
                }
                return -1;
            }
            w = words[word];
        }
        return (word << 6) + Long.numberOfTrailingZeros(w);
    }

    /**
     * Returns the smallest non-negative value at or above {@code from} that this set does not contain.
     *
     * @param from the value to start at
     * @return the next absent value, or {@code -1} if this set contains every value from {@code from} up to
     * {@link Integer#MAX_VALUE}
     */
    public int nextClearBit(int from) {
        if (from < 0) {
            from = 0;
        }
        int word = from >>> 6;
        long[] words = this.words;
        if (word >= words.length) {
            return from;
        }
        long w = ~words[word] & -1L << from;
        while (w == 0) {
            if (++word == words.length) {
                return word == MAX_WORDS ? -1 : word << 6;
            }
            w = ~words[word];
        }
        return (word << 6) + Long.numberOfTrailingZeros(w);
    }

    /**
     * Returns the largest element at or below {@code from}, or {@code -1} if there is none.
     *
     * @param from the value to start at
     * @return the previous element, or {@code -1}
     */
    public int previousSetBit(int from) {
        if (from < 0) {
            return -1;
        }
        int word = from >>> 6;
        long[] words = this.words;
        if (word >= used) {
            word = used - 1;
            from = -1;
        }
        if (word < 0) {
            return -1;
        }
        long w = words[word] & -1L >>> ~from;
        while (w == 0) {
            if (--word < 0) {
                return -1;
            }
            w = words[word];
        }
        return (word << 6) + 63 - Long.numberOfLeadingZeros(w);
    }

    @Override
    public void clear() {
        Arrays.fill(words, 0, used, 0);
        size = 0;
        used = 0;
    }

    @Override
    public void trimToSize() {
        int length = lastWord() + 1;
        if (length < words.length) {
            words = length == 0 ? SharedArrays.LONGS_0 : Arrays.copyOf(words, length);
        }
    }

    @Override
    public IntIterator iterator() {
        return new IntIterator() {

            private int next = nextSetBit(0);
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public int nextInt() {
                if (next < 0) {
                    throw new NoSuchElementException();
                }
                last = next;
                next = next == Integer.MAX_VALUE ? -1 : nextSetBit(next + 1);
                return last;
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                removeValue(last);
                last = -1;
            }

        };
    }

    @Override
    public void forEach(IntConsumer action) {
        long[] words = this.words;
        for (int i = 0, last = lastWord(); i <= last; i++) {
            for (long w = words[i]; w != 0; w &= w - 1) {
                action.accept((i << 6) + Long.numberOfTrailingZeros(w));
            }
        }
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
        long[] words = this.words;
        for (int i = 0, last = lastWord(); i <= last; i++) {
            for (long w = words[i]; w != 0; w &= w - 1) {
                if (!action.test((i << 6) + Long.numberOfTrailingZeros(w))) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        long[] words = this.words;
        int before = size;
        for (int i = 0, last = lastWord(); i <= last; i++) {
            for (long w = words[i]; w != 0; w &= w - 1) {
                int bit = Long.numberOfTrailingZeros(w);
                if (filter.test((i << 6) + bit)) {
                    words[i] &= ~(1L << bit);
                    size--;
                }
            }
        }
        return size != before;
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(new Spliterators.AbstractIntSpliterator(size,
                        Spliterator.ORDERED | Spliterator.SORTED | Spliterator.DISTINCT | Spliterator.NONNULL
                                | Spliterator.SIZED) {

                    private int next;

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
                        // Integer.MAX_VALUE is the one element whose successor is negative
                        int value = next < 0 ? -1 : nextSetBit(next);
                        if (value < 0) {
                            return false;
                        }
                        next = value + 1;
                        action.accept(value);
                        return true;
                    }

                    @Override
                    public Comparator<? super Integer> getComparator() {
                        return null;
                    }

                },
                false);
    }

    @Override
    public int[] toIntArray() {
        int[] array = new int[size];
        int[] i = { 0 };
        forEach(v -> array[i[0]++] = v);
        return array;
    }

    @Override
    public Set<Integer> asSet() {
        return new IntSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof IntBitSet other) {
            return size == other.size && Arrays.equals(words, 0, lastWord() + 1, other.words, 0, other.lastWord() + 1);
        }
        return o instanceof IntSet other && size == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += v);
        return h[0];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    /**
     * Returns the index of the last word that holds an element, or {@code -1} if this set is empty.
     */
    private int lastWord() {
        long[] words = this.words;
        int n = used;
        int i = n;
        while (i > 0 && words[i - 1] == 0) {
            i--;
        }
        if (i < n) {
            used = i;
        }
        return i - 1;
    }

    private void extend(int word) {
        if (word >= words.length) {
            words = Arrays.copyOf(words, Math.max(word + 1, Math.min(words.length << 1, MAX_WORDS)));
        }
        used = word + 1;
    }

    private boolean recount() {
        int before = size;
        int count = 0;
        for (int i = 0; i < used; i++) {
            count += Long.bitCount(words[i]);
        }
        size = count;
        return count != before;
    }

}
