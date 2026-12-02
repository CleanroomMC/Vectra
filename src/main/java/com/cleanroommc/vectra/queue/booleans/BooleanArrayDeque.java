/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.booleans;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.collection.booleans.BooleanIterator;
import com.cleanroommc.vectra.api.function.BooleanConsumer;
import com.cleanroommc.vectra.api.function.BooleanPredicate;
import com.cleanroommc.vectra.api.queue.booleans.BooleanSequence;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Bits;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.NoSuchElementException;
import java.util.stream.IntStream;

/**
 * Bit-packed {@link BooleanSequence} for FIFO queues and stacks. The circular array lets either end move
 * without shifting the remaining elements.
 * Adding at either end takes amortized O(1) time. Removing at either end takes O(1) time.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 */
public final class BooleanArrayDeque implements BooleanSequence, Trimmable {

    private static final int DEFAULT_CAPACITY = 64;

    /**
     * Ring of bits, 64 to a word. The capacity in bits is a power of two and at least one word.
     */
    private long[] elements;
    private int head;
    private int size;

    /**
     * Creates an empty deque.
     */
    public BooleanArrayDeque() {
        elements = SharedArrays.LONGS_0;
    }

    /**
     * Creates an empty deque with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative or greater than 2<sup>30</sup>
     */
    public BooleanArrayDeque(int capacity) {
        elements = capacity == 0 ? SharedArrays.LONGS_0 : new long[capacityFor(capacity) >> 6];
    }

    /**
     * Creates a deque containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public BooleanArrayDeque(BooleanCollection values) {
        boolean[] copy = values.toBooleanArray();
        elements = copy.length == 0 ? SharedArrays.LONGS_0 : new long[capacityFor(copy.length) >> 6];
        for (int i = 0; i < copy.length; i++) {
            Bits.set(elements, i, copy[i]);
        }
        size = copy.length;
    }

    private static int capacityFor(int capacity) {
        if (capacity < 0 || capacity > 1 << 30) {
            throw new IllegalArgumentException("Illegal capacity: " + capacity);
        }
        return Math.max(DEFAULT_CAPACITY, Integer.highestOneBit(capacity - 1) << 1);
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
    public boolean add(boolean value) {
        addLast(value);
        return true;
    }

    @Override
    public void addFirst(boolean value) {
        if (size == capacity()) {
            grow();
        }
        head = (head - 1) & (capacity() - 1);
        Bits.set(elements, head, value);
        size++;
    }

    @Override
    public void addLast(boolean value) {
        if (size == capacity()) {
            grow();
        }
        Bits.set(elements, (head + size) & (capacity() - 1), value);
        size++;
    }

    @Override
    public boolean firstBoolean() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return Bits.get(elements, head);
    }

    @Override
    public boolean lastBoolean() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return Bits.get(elements, (head + size - 1) & (capacity() - 1));
    }

    @Override
    public boolean removeFirstBoolean() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        boolean value = Bits.get(elements, head);
        head = (head + 1) & (capacity() - 1);
        size--;
        return value;
    }

    @Override
    public boolean removeLastBoolean() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return Bits.get(elements, (head + --size) & (capacity() - 1));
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
        head = 0;
        size = 0;
    }

    @Override
    public void trimToSize() {
        int capacity = size == 0 ? 0 : capacityFor(size);
        if (capacity < capacity()) {
            elements = capacity == 0 ? SharedArrays.LONGS_0 : copyTo(new long[capacity >> 6]);
            head = 0;
        }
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
                return Bits.get(elements, (head + (last = next++)) & (capacity() - 1));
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
        long[] elements = this.elements;
        int mask = capacity() - 1;
        for (int i = 0, n = size; i < n; i++) {
            action.accept(Bits.get(elements, (head + i) & mask));
        }
    }

    @Override
    public boolean forEachWhile(BooleanPredicate action) {
        long[] elements = this.elements;
        int mask = capacity() - 1;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test(Bits.get(elements, (head + i) & mask))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(BooleanPredicate filter) {
        long[] elements = this.elements;
        int mask = capacity() - 1;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                boolean e = Bits.get(elements, (head + i) & mask);
                if (!filter.test(e)) {
                    Bits.set(elements, (head + kept++) & mask, e);
                }
            }
        } finally {
            for (; i < n; i++) {
                Bits.set(elements, (head + kept++) & mask, Bits.get(elements, (head + i) & mask));
            }
            size = kept;
        }
        return kept != n;
    }

    @Override
    public IntStream intStream() {
        int end = head + size;
        int capacity = capacity();
        if (end <= capacity) {
            return ArraySpliterators.streamBits(elements, head, end);
        }
        return IntStream.concat(ArraySpliterators.streamBits(elements, head, capacity), ArraySpliterators.streamBits(
                        elements, 0, end - capacity));
    }

    @Override
    public boolean[] toBooleanArray() {
        boolean[] values = new boolean[size];
        int mask = capacity() - 1;
        for (int i = 0; i < values.length; i++) {
            values[i] = Bits.get(elements, (head + i) & mask);
        }
        return values;
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(boolean value) {
        long[] elements = this.elements;
        int mask = capacity() - 1;
        for (int i = 0, n = size; i < n; i++) {
            if (Bits.get(elements, (head + i) & mask) == value) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Removes the element {@code index} places after the head, moving whichever side of it is shorter.
     */
    private void removeAt(int index) {
        long[] elements = this.elements;
        int mask = capacity() - 1;
        int hole = (head + index) & mask;
        if (index < size >>> 1) {
            if (hole < head) {
                Bits.copy(elements, 0, elements, 1, hole);
                Bits.set(elements, 0, Bits.get(elements, mask));
                hole = mask;
            }
            Bits.copy(elements, head, elements, head + 1, hole - head);
            head = (head + 1) & mask;
        } else {
            int last = (head + size - 1) & mask;
            if (hole > last) {
                Bits.copy(elements, hole + 1, elements, hole, mask - hole);
                Bits.set(elements, mask, Bits.get(elements, 0));
                hole = 0;
            }
            Bits.copy(elements, hole + 1, elements, hole, last - hole);
        }
        size--;
    }

    private int capacity() {
        return elements.length << 6;
    }

    private long[] copyTo(long[] target) {
        int first = Math.min(size, capacity() - head);
        Bits.copy(elements, head, target, 0, first);
        Bits.copy(elements, 0, target, first, size - first);
        return target;
    }

    private void grow() {
        int length = elements.length;
        if (length == 1 << 24) {
            throw new IllegalStateException("Deque too large");
        }
        elements = copyTo(new long[length == 0 ? DEFAULT_CAPACITY >> 6 : length << 1]);
        head = 0;
    }

}
