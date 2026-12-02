/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.queue.doubles.DoubleSequence;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;

/**
 * {@link DoubleSequence} for FIFO queues and stacks. The circular array lets either end move
 * without shifting the remaining elements.
 * Adding at either end takes amortized O(1) time. Removing at either end takes O(1) time.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 */
public final class DoubleArrayDeque implements DoubleSequence, Trimmable {

    private static final int DEFAULT_CAPACITY = 16;

    private double[] elements;
    private int head;
    private int size;

    /**
     * Creates an empty deque.
     */
    public DoubleArrayDeque() {
        elements = SharedArrays.DOUBLES_0;
    }

    /**
     * Creates an empty deque with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative or greater than 2<sup>30</sup>
     */
    public DoubleArrayDeque(int capacity) {
        elements = capacity == 0 ? SharedArrays.DOUBLES_0 : new double[capacityFor(capacity)];
    }

    /**
     * Creates a deque containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public DoubleArrayDeque(DoubleCollection values) {
        double[] copy = values.toDoubleArray();
        elements = copy.length == 0 ? SharedArrays.DOUBLES_0 : new double[capacityFor(copy.length)];
        System.arraycopy(copy, 0, elements, 0, copy.length);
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
    public boolean contains(double value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean add(double value) {
        addLast(value);
        return true;
    }

    @Override
    public void addFirst(double value) {
        if (size == elements.length) {
            grow();
        }
        head = (head - 1) & (elements.length - 1);
        elements[head] = value;
        size++;
    }

    @Override
    public void addLast(double value) {
        if (size == elements.length) {
            grow();
        }
        elements[(head + size) & (elements.length - 1)] = value;
        size++;
    }

    @Override
    public double firstDouble() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[head];
    }

    @Override
    public double lastDouble() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[(head + size - 1) & (elements.length - 1)];
    }

    @Override
    public double removeFirstDouble() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        double value = elements[head];
        head = (head + 1) & (elements.length - 1);
        size--;
        return value;
    }

    @Override
    public double removeLastDouble() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[(head + --size) & (elements.length - 1)];
    }

    @Override
    public boolean removeValue(double value) {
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
        if (capacity < elements.length) {
            elements = capacity == 0 ? SharedArrays.DOUBLES_0 : copyTo(new double[capacity]);
            head = 0;
        }
    }

    @Override
    public DoubleIterator iterator() {
        return new DoubleIterator() {

            private int next;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public double nextDouble() {
                if (next >= size) {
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
    public void forEach(DoubleConsumer action) {
        double[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size; i < n; i++) {
            action.accept(elements[(head + i) & mask]);
        }
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        double[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test(elements[(head + i) & mask])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        double[] elements = this.elements;
        int mask = elements.length - 1;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                double e = elements[(head + i) & mask];
                if (!filter.test(e)) {
                    elements[(head + kept++) & mask] = e;
                }
            }
        } finally {
            for (; i < n; i++) {
                elements[(head + kept++) & mask] = elements[(head + i) & mask];
            }
            size = kept;
        }
        return kept != n;
    }

    @Override
    public DoubleStream doubleStream() {
        int end = head + size;
        if (end <= elements.length) {
            return Arrays.stream(elements, head, end);
        }
        return DoubleStream.concat(Arrays.stream(elements, head, elements.length), Arrays.stream(elements, 0,
                        end - elements.length));
    }

    @Override
    public double[] toDoubleArray() {
        return copyTo(new double[size]);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(double value) {
        double[] elements = this.elements;
        int mask = elements.length - 1;
        for (int i = 0, n = size; i < n; i++) {
            if (Double.doubleToLongBits(elements[(head + i) & mask]) == Double.doubleToLongBits(value)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Removes the element {@code index} places after the head, moving whichever side of it is shorter.
     */
    private void removeAt(int index) {
        double[] elements = this.elements;
        int mask = elements.length - 1;
        if (index < size >>> 1) {
            for (int i = index; i > 0; i--) {
                elements[(head + i) & mask] = elements[(head + i - 1) & mask];
            }
            head = (head + 1) & mask;
        } else {
            for (int i = index + 1; i < size; i++) {
                elements[(head + i - 1) & mask] = elements[(head + i) & mask];
            }
        }
        size--;
    }

    private double[] copyTo(double[] target) {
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
        elements = copyTo(new double[length == 0 ? DEFAULT_CAPACITY : length << 1]);
        head = 0;
    }

}
