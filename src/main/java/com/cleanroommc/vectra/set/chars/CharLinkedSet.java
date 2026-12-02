/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.set.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.set.chars.CharOrderedSet;
import com.cleanroommc.vectra.api.set.chars.CharSet;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.Hashing;
import com.cleanroommc.vectra.internal.Linear;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.chars.CharSetView;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * {@link CharHashSet} that keeps insertion order, like {@link java.util.LinkedHashSet}. An array lists the slots in
 * insertion order and each slot records its place in it, so iteration, streams and {@code forEach} walk that array
 * instead of chasing links. Adding a present element keeps its position.
 *
 * <p>Modifying the set other than through the active iterator while iterating is undefined.
 */
public final class CharLinkedSet implements CharOrderedSet, Trimmable {

    private char[] keys;

    // Index of each slot's entry in order
    private int[] ranks;

    // Slots in encounter order from head to tail, exclusive, with -1 where an entry left. Both ends hold an entry.
    private int[] order;
    private int head;
    private int tail;
    private int size;
    private boolean containsZero;

    /**
     * Creates an empty set.
     */
    public CharLinkedSet() {
        keys = new char[Linear.DEFAULT_CAPACITY + 1];
        ranks = new int[Linear.DEFAULT_CAPACITY + 1];
        order = new int[Linear.DEFAULT_CAPACITY];
    }

    /**
     * Creates an empty set that holds {@code expectedSize} elements before it resizes.
     *
     * <p>An {@code expectedSize} of 0 defers allocation to the first insertion.
     *
     * @param expectedSize the number of elements to expect
     * @throws IllegalArgumentException if {@code expectedSize} is negative, or so large that the table would exceed
     * 2<sup>30</sup> slots
     */
    public CharLinkedSet(int expectedSize) {
        int capacity = Linear.capacityFor(expectedSize);
        if (expectedSize > 0) {
            keys = new char[capacity + 1];
            ranks = new int[capacity + 1];
            order = new int[expectedSize];
        } else {
            keys = SharedArrays.CHARS_2;
            ranks = SharedArrays.INTS_2;
            order = SharedArrays.INTS_2;
        }
    }

    /**
     * Creates a set containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public CharLinkedSet(CharCollection values) {
        this(values.size());
        values.forEach(this::add);
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(char value) {
        return find(value) >= 0;
    }

    @Override
    public boolean add(char value) {
        int slot = locate(value);
        if (slot >= 0) {
            return false;
        }
        insert(~slot, value);
        return true;
    }

    @Override
    public boolean removeValue(char value) {
        int slot = find(value);
        if (slot < 0) {
            return false;
        }
        eraseAt(slot);
        return true;
    }

    @Override
    public void clear() {
        if (size != 0) {
            Arrays.fill(keys, (char) 0);
            containsZero = false;
            size = 0;
            head = 0;
            tail = 0;
        }
    }

    @Override
    public void trimToSize() {
        int capacity = Linear.capacityFor(size);
        if (capacity < keys.length - 1) {
            rehash(capacity);
        }
    }

    @Override
    public char firstChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[head]];
    }

    @Override
    public char lastChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return keys[order[tail - 1]];
    }

    @Override
    public char removeFirstChar() {
        return removeSlot(size == 0 ? -1 : order[head]);
    }

    @Override
    public char removeLastChar() {
        return removeSlot(size == 0 ? -1 : order[tail - 1]);
    }

    /**
     * Moves {@code value} to the front of the encounter order.
     *
     * @param value the element to move
     * @return {@code true} if this set contains {@code value}
     */
    public boolean moveToFirst(char value) {
        int slot = find(value);
        if (slot < 0) {
            return false;
        }
        if (ranks[slot] != head) {
            unlinkSlot(slot);
            prepend(slot);
        }
        return true;
    }

    /**
     * Moves {@code value} to the back of the encounter order.
     *
     * @param value the element to move
     * @return {@code true} if this set contains {@code value}
     */
    public boolean moveToLast(char value) {
        int slot = find(value);
        if (slot < 0) {
            return false;
        }
        if (ranks[slot] != tail - 1) {
            unlinkSlot(slot);
            append(slot);
        }
        return true;
    }

    @Override
    public CharOrderedSet reversed() {
        return new Reversed();
    }

    @Override
    public CharIterator iterator() {
        return new Iter(false);
    }

    @Override
    public void forEach(CharConsumer action) {
        int[] order = this.order;
        for (int r = head; r < tail; r++) {
            int i = order[r];
            if (i >= 0) {
                action.accept(keys[i]);
            }
        }
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        return forEachWhile(action, false);
    }

    private boolean forEachWhile(CharPredicate action, boolean descending) {
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i])) {
                    return false;
                }
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                if (!action.test(keys[i])) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        int before = size;
        for (Iter it = new Iter(false); it.hasNext();) {
            if (filter.test(it.nextChar())) {
                it.remove();
            }
        }
        return size != before;
    }

    @Override
    public IntStream intStream() {
        return stream(false);
    }

    @Override
    public char[] toCharArray() {
        return toArray(false);
    }

    @Override
    public Set<Character> asSet() {
        return new CharSetView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof CharSet other && size() == other.size() && forEachWhile(other::contains);
    }

    @Override
    public int hashCode() {
        int[] h = { 0 };
        forEach(v -> h[0] += Character.hashCode(v));
        return h[0];
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private char removeSlot(int slot) {
        if (slot < 0) {
            throw new NoSuchElementException();
        }
        char value = keys[slot];
        eraseAt(slot);
        return value;
    }

    private IntStream stream(boolean descending) {
        return StreamSupport.intStream(new Spliterators.AbstractIntSpliterator(size,
                        Spliterator.ORDERED | Spliterator.DISTINCT | Spliterator.NONNULL | Spliterator.SIZED) {

                    private int rank = descending ? tail - 1 : head;

                    @Override
                    public boolean tryAdvance(IntConsumer action) {
                        if (rank < head || rank >= tail) {
                            return false;
                        }
                        int i = order[rank];
                        rank = step(rank, descending);
                        action.accept(keys[i]);
                        return true;
                    }

                },
                false);
    }

    private char[] toArray(boolean descending) {
        char[] array = new char[size];
        int n = 0;
        int[] order = this.order;
        if (descending) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                array[n++] = keys[i];
            }
        } else {
            for (int r = head; r < tail; r++) {
                int i = order[r];
                if (i < 0) {
                    continue;
                }
                array[n++] = keys[i];
            }
        }
        return array;
    }

    private int find(char key) {
        char[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : -1;
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            char k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return -1;
            }
        }
    }

    /**
     * Returns the slot holding {@code key}, or the complement of the slot to insert it into.
     */
    private int locate(char key) {
        char[] keys = this.keys;
        int mask = keys.length - 2;
        if (key == 0) {
            return containsZero ? mask + 1 : ~(mask + 1);
        }
        for (int i = Hashing.mix(key) & mask;; i = (i + 1) & mask) {
            char k = keys[i];
            if (k == key) {
                return i;
            }
            if (k == 0) {
                return ~i;
            }
        }
    }

    private void insert(int slot, char key) {
        if (keys == SharedArrays.CHARS_2) {
            keys = new char[Linear.DEFAULT_CAPACITY + 1];
            ranks = new int[Linear.DEFAULT_CAPACITY + 1];
            order = new int[Linear.DEFAULT_CAPACITY];
            slot = ~locate(key);
        }
        if (key == 0) {
            containsZero = true;
        }
        keys[slot] = key;
        append(slot);
        if (++size > Linear.maxFill(keys.length - 1)) {
            rehash((keys.length - 1) << 1);
        }
    }

    private void eraseAt(int slot) {
        unlinkSlot(slot);
        size--;
        if (slot == keys.length - 1) {
            containsZero = false;
        } else {
            shift(slot);
        }
    }

    /**
     * Closes the gap at {@code pos} by moving later entries of the same cluster back.
     */
    private void shift(int pos) {
        char[] keys = this.keys;
        int mask = keys.length - 2;
        for (;;) {
            int last = pos;
            pos = (pos + 1) & mask;
            char k;
            for (;;) {
                if ((k = keys[pos]) == 0) {
                    keys[last] = 0;
                    return;
                }
                if (Linear.canShift(last, pos, Hashing.mix(k) & mask)) {
                    break;
                }
                pos = (pos + 1) & mask;
            }
            keys[last] = k;
            int rank = ranks[pos];
            ranks[last] = rank;
            order[rank] = last;
        }
    }

    /**
     * Rebuilds the table at {@code capacity}, inserting entries in encounter order and packing the order.
     */
    private void rehash(int capacity) {
        char[] oldKeys = keys;
        int[] oldOrder = order;
        char[] keys = new char[capacity + 1];
        int[] ranks = new int[capacity + 1];
        int[] order = new int[Math.max(Linear.DEFAULT_CAPACITY, size << 1)];
        int mask = capacity - 1;
        int n = 0;
        for (int r = head; r < tail; r++) {
            int j = oldOrder[r];
            if (j < 0) {
                continue;
            }
            char k = oldKeys[j];
            int i = capacity;
            if (k != 0) {
                i = Hashing.mix(k) & mask;
                while (keys[i] != 0) {
                    i = (i + 1) & mask;
                }
            }
            keys[i] = k;
            ranks[i] = n;
            order[n++] = i;
        }
        head = 0;
        tail = n;
        this.keys = keys;
        this.ranks = ranks;
        this.order = order;
    }

    private void append(int slot) {
        if (tail == order.length) {
            pack(0);
        }
        ranks[slot] = tail;
        order[tail++] = slot;
    }

    private void prepend(int slot) {
        if (head == 0) {
            pack(Math.max(1, size >> 2));
        }
        ranks[slot] = --head;
        order[head] = slot;
    }

    /**
     * Removes the holes from order and starts it at {@code front}, leaving room behind the entries for three times as
     * many.
     */
    private void pack(int front) {
        int[] old = order;
        int length = Math.max(Linear.DEFAULT_CAPACITY, front + (size << 2));
        // Packing to the front moves entries left, so it can reuse the array
        int[] order = front == 0 && length <= old.length ? old : new int[length];
        int[] ranks = this.ranks;
        int n = front;

        // Branch-free, since holes fall at random
        for (int r = head; r < tail; r++) {
            int i = old[r];
            order[n] = i;
            n += ~i >>> 31;
        }
        for (int r = front; r < n; r++) {
            ranks[order[r]] = r;
        }
        head = front;
        tail = n;
        this.order = order;
    }

    private void unlinkSlot(int slot) {
        int[] order = this.order;
        int rank = ranks[slot];
        order[rank] = -1;
        if (rank == head) {
            head++;
            while (head < tail && order[head] < 0) {
                head++;
            }
        } else if (rank == tail - 1) {
            tail--;
            while (tail > head && order[tail - 1] < 0) {
                tail--;
            }
        }
    }

    /**
     * Returns the next rank after {@code rank} that holds an entry, or one past the end.
     */
    private int step(int rank, boolean descending) {
        int[] order = this.order;
        if (descending) {
            rank--;
            while (rank >= head && order[rank] < 0) {
                rank--;
            }
        } else {
            rank++;
            while (rank < tail && order[rank] < 0) {
                rank++;
            }
        }
        return rank;
    }

    private final class Iter implements CharIterator {

        private final boolean descending;

        private int next;
        private int current = -1;

        Iter(boolean descending) {
            this.descending = descending;
            next = descending ? tail - 1 : head;
        }

        @Override
        public boolean hasNext() {
            return next >= head && next < tail;
        }

        @Override
        public char nextChar() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            current = order[next];
            next = step(next, descending);
            return keys[current];
        }

        @Override
        public void remove() {
            if (current < 0) {
                throw new IllegalStateException();
            }
            eraseAt(current);
            current = -1;
        }

    }

    /**
     * View in reverse encounter order. Writes reach the set.
     */
    private final class Reversed implements CharOrderedSet {

        @Override
        public int size() {
            return CharLinkedSet.this.size();
        }

        @Override
        public boolean contains(char value) {
            return CharLinkedSet.this.contains(value);
        }

        @Override
        public boolean add(char value) {
            return CharLinkedSet.this.add(value);
        }

        @Override
        public boolean removeValue(char value) {
            return CharLinkedSet.this.removeValue(value);
        }

        @Override
        public void clear() {
            CharLinkedSet.this.clear();
        }

        @Override
        public boolean removeIf(CharPredicate filter) {
            return CharLinkedSet.this.removeIf(filter);
        }

        @Override
        public CharIterator iterator() {
            return new Iter(true);
        }

        @Override
        public void forEach(CharConsumer action) {
            for (int r = tail - 1; r >= head; r--) {
                int i = order[r];
                if (i >= 0) {
                    action.accept(keys[i]);
                }
            }
        }

        @Override
        public boolean forEachWhile(CharPredicate action) {
            return CharLinkedSet.this.forEachWhile(action, true);
        }

        @Override
        public IntStream intStream() {
            return CharLinkedSet.this.stream(true);
        }

        @Override
        public char[] toCharArray() {
            return CharLinkedSet.this.toArray(true);
        }

        @Override
        public Set<Character> asSet() {
            return new CharSetView(this);
        }

        @Override
        public char firstChar() {
            return CharLinkedSet.this.lastChar();
        }

        @Override
        public char lastChar() {
            return CharLinkedSet.this.firstChar();
        }

        @Override
        public char removeFirstChar() {
            return CharLinkedSet.this.removeLastChar();
        }

        @Override
        public char removeLastChar() {
            return CharLinkedSet.this.removeFirstChar();
        }

        @Override
        public CharOrderedSet reversed() {
            return CharLinkedSet.this;
        }

        @Override
        public boolean equals(Object o) {
            return o == this || o instanceof CharSet other && size() == other.size() && forEachWhile(other::contains);
        }

        @Override
        public int hashCode() {
            int[] h = { 0 };
            forEach(v -> h[0] += Character.hashCode(v));
            return h[0];
        }

        @Override
        public String toString() {
            return Contracts.toString(this);
        }

    }

}
