/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.queue.longs.LongSequence;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;

/**
 * {@link LongSequence} for FIFO queues and stacks. The circular array lets either end move
 * without shifting the remaining elements.
 * Adding at either end takes amortized O(1) time. Removing at either end takes O(1) time.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 */
public final class LongArrayDeque implements LongSequence, Trimmable {

    private static final int DEFAULT_CAPACITY = 16;

    private long[] elements;

    // The counter difference stays valid across integer overflow. Only array indices wrap at capacity.
    private int head;
    private int tail;

    /**
     * Creates an empty deque.
     */
    public LongArrayDeque() {
        elements = SharedArrays.LONGS_0;
    }

    /**
     * Creates an empty deque with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative or greater than 2<sup>30</sup>
     */
    public LongArrayDeque(int capacity) {
        elements = capacity == 0 ? SharedArrays.LONGS_0 : new long[capacityFor(capacity)];
    }

    /**
     * Creates a deque containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public LongArrayDeque(LongCollection values) {
        long[] copy = values.toLongArray();
        elements = copy.length == 0 ? SharedArrays.LONGS_0 : new long[capacityFor(copy.length)];
        System.arraycopy(copy, 0, elements, 0, copy.length);
        tail = copy.length;
    }

    private static int capacityFor(int capacity) {
        if (capacity < 0 || capacity > 1 << 30) {
            throw new IllegalArgumentException("Illegal capacity: " + capacity);
        }
        return Math.max(DEFAULT_CAPACITY, Integer.highestOneBit(capacity - 1) << 1);
    }

    @Override
    public int size() {
        return tail - head;
    }

    @Override
    public boolean contains(long value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean add(long value) {
        addLast(value);
        return true;
    }

    @Override
    public void addFirst(long value) {
        if (tail - head == elements.length) {
            grow();
        }
        elements[--head & (elements.length - 1)] = value;
    }

    @Override
    public void addLast(long value) {
        if (tail - head == elements.length) {
            grow();
        }
        elements[tail++ & (elements.length - 1)] = value;
    }

    @Override
    public long firstLong() {
        if (head == tail) {
            throw new NoSuchElementException();
        }
        return elements[head & (elements.length - 1)];
    }

    @Override
    public long lastLong() {
        if (head == tail) {
            throw new NoSuchElementException();
        }
        return elements[(tail - 1) & (elements.length - 1)];
    }

    @Override
    public long removeFirstLong() {
        if (head == tail) {
            throw new NoSuchElementException();
        }
        return elements[head++ & (elements.length - 1)];
    }

    @Override
    public long removeLastLong() {
        if (head == tail) {
            throw new NoSuchElementException();
        }
        return elements[--tail & (elements.length - 1)];
    }

    @Override
    public boolean removeValue(long value) {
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
        tail = 0;
    }

    @Override
    public void trimToSize() {
        int size = size();
        int capacity = size == 0 ? 0 : capacityFor(size);
        if (capacity < elements.length) {
            elements = capacity == 0 ? SharedArrays.LONGS_0 : copyTo(new long[capacity]);
            head = 0;
            tail = size;
        }
    }

    @Override
    public LongIterator iterator() {
        return new LongIterator() {

            private int next;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next < size();
            }

            @Override
            public long nextLong() {
                if (next >= size()) {
                    throw new NoSuchElementException();
                }
                return elements[(head + (last = next++)) & (elements.length - 1)];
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
    public void forEach(LongConsumer action) {
        long[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size(); i < n; i++) {
            action.accept(elements[(head + i) & mask]);
        }
    }

    @Override
    public boolean forEachWhile(LongPredicate action) {
        long[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size(); i < n; i++) {
            if (!action.test(elements[(head + i) & mask])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(LongPredicate filter) {
        long[] elements = this.elements;
        int mask = elements.length - 1;
        int n = size();
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                long e = elements[(head + i) & mask];
                if (!filter.test(e)) {
                    elements[(head + kept++) & mask] = e;
                }
            }
        } finally {
            for (; i < n; i++) {
                elements[(head + kept++) & mask] = elements[(head + i) & mask];
            }
            tail = head + kept;
        }
        return kept != n;
    }

    @Override
    public LongStream longStream() {
        int head = this.head & (elements.length - 1);
        int end = head + size();
        if (end <= elements.length) {
            return Arrays.stream(elements, head, end);
        }
        return LongStream.concat(Arrays.stream(elements, head, elements.length), Arrays.stream(elements, 0,
                        end - elements.length));
    }

    @Override
    public long[] toLongArray() {
        return copyTo(new long[size()]);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(long value) {
        long[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size(); i < n; i++) {
            if (elements[(head + i) & mask] == value) {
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
        int mask = elements.length - 1;
        if (index < size() >>> 1) {
            for (int i = index; i > 0; i--) {
                elements[(head + i) & mask] = elements[(head + i - 1) & mask];
            }
            head++;
        } else {
            for (int i = index + 1, n = size(); i < n; i++) {
                elements[(head + i - 1) & mask] = elements[(head + i) & mask];
            }
            tail--;
        }
    }

    private long[] copyTo(long[] target) {
        int head = this.head & (elements.length - 1);
        int size = size();
        int first = Math.min(size, elements.length - head);
        System.arraycopy(elements, head, target, 0, first);
        System.arraycopy(elements, 0, target, first, size - first);
        return target;
    }

    private void grow() {
        int length = elements.length;
        if (length == 1 << 30) {
            throw new IllegalStateException("Deque too large");
        }
        elements = copyTo(new long[length == 0 ? DEFAULT_CAPACITY : length << 1]);
        tail -= head;
        head = 0;
    }

}
