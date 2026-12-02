/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.queue.ints.IntSequence;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

/**
 * {@link IntSequence} for FIFO queues and stacks. The circular array lets either end move
 * without shifting the remaining elements.
 * Adding at either end takes amortized O(1) time. Removing at either end takes O(1) time.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 */
public final class IntArrayDeque implements IntSequence, Trimmable {

    private static final int DEFAULT_CAPACITY = 16;

    private int[] elements;

    // The counter difference stays valid across integer overflow. Only array indices wrap at capacity.
    private int head;
    private int tail;

    /**
     * Creates an empty deque.
     */
    public IntArrayDeque() {
        elements = SharedArrays.INTS_0;
    }

    /**
     * Creates an empty deque with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative or greater than 2<sup>30</sup>
     */
    public IntArrayDeque(int capacity) {
        elements = capacity == 0 ? SharedArrays.INTS_0 : new int[capacityFor(capacity)];
    }

    /**
     * Creates a deque containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public IntArrayDeque(IntCollection values) {
        int[] copy = values.toIntArray();
        elements = copy.length == 0 ? SharedArrays.INTS_0 : new int[capacityFor(copy.length)];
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
    public boolean contains(int value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean add(int value) {
        addLast(value);
        return true;
    }

    @Override
    public void addFirst(int value) {
        if (tail - head == elements.length) {
            grow();
        }
        elements[--head & (elements.length - 1)] = value;
    }

    @Override
    public void addLast(int value) {
        if (tail - head == elements.length) {
            grow();
        }
        elements[tail++ & (elements.length - 1)] = value;
    }

    @Override
    public int firstInt() {
        if (head == tail) {
            throw new NoSuchElementException();
        }
        return elements[head & (elements.length - 1)];
    }

    @Override
    public int lastInt() {
        if (head == tail) {
            throw new NoSuchElementException();
        }
        return elements[(tail - 1) & (elements.length - 1)];
    }

    @Override
    public int removeFirstInt() {
        if (head == tail) {
            throw new NoSuchElementException();
        }
        return elements[head++ & (elements.length - 1)];
    }

    @Override
    public int removeLastInt() {
        if (head == tail) {
            throw new NoSuchElementException();
        }
        return elements[--tail & (elements.length - 1)];
    }

    @Override
    public boolean removeValue(int value) {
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
            elements = capacity == 0 ? SharedArrays.INTS_0 : copyTo(new int[capacity]);
            head = 0;
            tail = size;
        }
    }

    @Override
    public IntIterator iterator() {
        return new IntIterator() {

            private int next;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next < size();
            }

            @Override
            public int nextInt() {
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
    public void forEach(IntConsumer action) {
        int[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size(); i < n; i++) {
            action.accept(elements[(head + i) & mask]);
        }
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
        int[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size(); i < n; i++) {
            if (!action.test(elements[(head + i) & mask])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        int[] elements = this.elements;
        int mask = elements.length - 1;
        int n = size();
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                int e = elements[(head + i) & mask];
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
    public IntStream intStream() {
        int head = this.head & (elements.length - 1);
        int end = head + size();
        if (end <= elements.length) {
            return Arrays.stream(elements, head, end);
        }
        return IntStream.concat(Arrays.stream(elements, head, elements.length), Arrays.stream(elements, 0,
                        end - elements.length));
    }

    @Override
    public int[] toIntArray() {
        return copyTo(new int[size()]);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(int value) {
        int[] elements = this.elements;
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
        int[] elements = this.elements;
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

    private int[] copyTo(int[] target) {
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
        elements = copyTo(new int[length == 0 ? DEFAULT_CAPACITY : length << 1]);
        tail -= head;
        head = 0;
    }

}
