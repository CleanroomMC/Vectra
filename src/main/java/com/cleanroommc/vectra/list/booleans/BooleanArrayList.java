/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.booleans;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.collection.booleans.BooleanIterator;
import com.cleanroommc.vectra.api.function.BooleanConsumer;
import com.cleanroommc.vectra.api.function.BooleanPredicate;
import com.cleanroommc.vectra.api.list.booleans.BooleanList;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.booleans.BooleanListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * Resizable {@link BooleanList} with one bit per element. Indexed access takes O(1) time.
 * Appending takes amortized O(1) time.
 */
public final class BooleanArrayList implements BooleanList, Trimmable {

    private static final int DEFAULT_WORDS = 1;

    /**
     * Element {@code i} is bit {@code i & 63} of word {@code i >>> 6}. Bits at and above {@code size} are clear.
     */
    private long[] words;
    private int size;

    /**
     * Creates an empty list. The backing array is allocated on the first insertion.
     */
    public BooleanArrayList() {
        words = SharedArrays.LONGS_0;
    }

    /**
     * Creates an empty list with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public BooleanArrayList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        words = capacity == 0 ? SharedArrays.LONGS_0 : new long[wordsFor(capacity)];
    }

    /**
     * Creates a list containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public BooleanArrayList(BooleanCollection values) {
        boolean[] copy = values.toBooleanArray();
        words = copy.length == 0 ? SharedArrays.LONGS_0 : new long[wordsFor(copy.length)];
        for (int i = 0; i < copy.length; i++) {
            if (copy[i]) {
                words[i >>> 6] |= 1L << i;
            }
        }
        size = copy.length;
    }

    static void shiftRight(long[] words, int index, int size) {
        int w = index >>> 6;
        for (int i = size >>> 6; i > w; i--) {
            words[i] = words[i] << 1 | words[i - 1] >>> 63;
        }
        long low = (1L << index) - 1;
        words[w] = words[w] & low | (words[w] & ~low) << 1;
    }

    static void shiftLeft(long[] words, int index, int size) {
        int w = index >>> 6;
        long low = (1L << index) - 1;
        words[w] = words[w] & low | words[w] >>> 1 & ~low;
        for (int i = w + 1, last = (size - 1) >>> 6; i <= last; i++) {
            words[i - 1] |= words[i] << 63;
            words[i] >>>= 1;
        }
    }

    private static int wordsFor(int bits) {
        return (bits + 63) >>> 6;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(boolean value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean get(int index) {
        Objects.checkIndex(index, size);
        return bit(index);
    }

    @Override
    public boolean set(int index, boolean value) {
        Objects.checkIndex(index, size);
        boolean old = bit(index);
        put(index, value);
        return old;
    }

    @Override
    public boolean flip(int index) {
        Objects.checkIndex(index, size);
        return ((words[index >>> 6] ^= 1L << index) & 1L << index) != 0;
    }

    @Override
    public boolean add(boolean value) {
        ensureCapacity(size + 1);
        put(size++, value);
        return true;
    }

    @Override
    public void add(int index, boolean value) {
        Objects.checkIndex(index, size + 1);
        ensureCapacity(size + 1);
        shiftRight(words, index, size);
        put(index, value);
        size++;
    }

    @Override
    public boolean addAll(boolean... values) {
        int n = values.length;
        ensureCapacity(size + n);
        for (boolean value : values) {
            put(size++, value);
        }
        return n != 0;
    }

    @Override
    public boolean removeAt(int index) {
        Objects.checkIndex(index, size);
        boolean old = bit(index);
        shiftLeft(words, index, size);
        size--;
        return old;
    }

    @Override
    public boolean removeValue(boolean value) {
        int index = indexOf(value);
        if (index < 0) {
            return false;
        }
        removeAt(index);
        return true;
    }

    @Override
    public void clear() {
        Arrays.fill(words, 0, wordsFor(size), 0L);
        size = 0;
    }

    @Override
    public void trimToSize() {
        int n = wordsFor(size);
        if (n < words.length) {
            words = n == 0 ? SharedArrays.LONGS_0 : Arrays.copyOf(words, n);
        }
    }

    @Override
    public int indexOf(boolean value) {
        long[] words = this.words;
        for (int w = 0, n = wordsFor(size); w < n; w++) {
            long word = value ? words[w] : ~words[w];
            if (word != 0) {
                int i = w << 6 | Long.numberOfTrailingZeros(word);
                return i < size ? i : -1;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(boolean value) {
        long[] words = this.words;
        int top = (size - 1) >> 6;
        for (int w = top; w >= 0; w--) {
            long word = value ? words[w] : ~words[w];
            if (w == top) {
                word &= -1L >>> 63 - (size - 1 & 63);
            }
            if (word != 0) {
                return w << 6 | 63 - Long.numberOfLeadingZeros(word);
            }
        }
        return -1;
    }

    @Override
    public boolean firstBoolean() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return bit(0);
    }

    @Override
    public boolean lastBoolean() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return bit(size - 1);
    }

    @Override
    public BooleanIterator iterator() {
        return new BooleanIterator() {

            private int next;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public boolean nextBoolean() {
                if (next >= size) {
                    throw new NoSuchElementException();
                }
                return bit(last = next++);
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                removeAt(last);
                next = last;
                last = -1;
            }

        };
    }

    @Override
    public void forEach(BooleanConsumer action) {
        for (int i = 0, n = size; i < n; i++) {
            action.accept(bit(i));
        }
    }

    @Override
    public boolean forEachWhile(BooleanPredicate action) {
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test(bit(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(BooleanPredicate filter) {
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                boolean e = bit(i);
                if (!filter.test(e)) {
                    put(kept++, e);
                }
            }
        } finally {
            for (; i < n; i++) {
                put(kept++, bit(i));
            }
            for (int j = kept; j < n; j++) {
                put(j, false);
            }
            size = kept;
        }
        return kept != n;
    }

    @Override
    public boolean[] toBooleanArray() {
        boolean[] out = new boolean[size];
        for (int i = 0; i < out.length; i++) {
            out[i] = bit(i);
        }
        return out;
    }

    @Override
    public IntStream intStream() {
        return IntStream.range(0, size).map(i -> (int) (words[i >>> 6] >>> i) & 1);
    }

    @Override
    public List<Boolean> asList() {
        return new BooleanListView(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof BooleanList other) || size != other.size()) {
            return false;
        }

        // A concurrent list can change size after the check
        boolean[] theirs = other.toBooleanArray();
        if (theirs.length != size) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            if (bit(i) != theirs[i]) {
                return false;
            }
        }
        return true;
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (int i = 0; i < size; i++) {
            h = 31 * h + Boolean.hashCode(bit(i));
        }
        return h;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(bit(i));
        }
        return sb.append(']').toString();
    }

    private boolean bit(int index) {
        return (words[index >>> 6] & 1L << index) != 0;
    }

    private void put(int index, boolean value) {
        if (value) {
            words[index >>> 6] |= 1L << index;
        } else {
            words[index >>> 6] &= ~(1L << index);
        }
    }

    private void ensureCapacity(int bits) {
        int length = words.length;
        if (bits > length << 6) {
            words = Arrays.copyOf(words, Math.max(wordsFor(bits),
                            length == 0 ? DEFAULT_WORDS : length + (length >> 1) + 1));
        }
    }

}
