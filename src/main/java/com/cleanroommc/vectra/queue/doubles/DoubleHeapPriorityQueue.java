/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.queue.doubles.DoublePriorityQueue;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;

/**
 * {@link DoublePriorityQueue} for repeatedly removing the highest-priority element. The binary heap
 * keeps that element at the root. {@link #add} takes amortized O(log n) time,
 * {@link #removeFirstDouble()} takes O(log n) time and {@link #firstDouble()} takes O(1) time.
 * Natural ordering compares values directly without a comparator.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 */
public final class DoubleHeapPriorityQueue implements DoublePriorityQueue, Trimmable {

    private static final int DEFAULT_CAPACITY = 16;

    private final DoubleComparator comparator;

    private double[] heap;
    private int size;

    /**
     * Creates an empty queue in natural order.
     */
    public DoubleHeapPriorityQueue() {
        this(0, null);
    }

    /**
     * Creates an empty queue ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for the natural order
     */
    public DoubleHeapPriorityQueue(DoubleComparator comparator) {
        this(0, comparator);
    }

    /**
     * Creates an empty queue ordered by {@code comparator}, with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @param comparator the order, or {@code null} for the natural order
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public DoubleHeapPriorityQueue(int capacity, DoubleComparator comparator) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        this.comparator = comparator;
        heap = capacity == 0 ? SharedArrays.DOUBLES_0 : new double[capacity];
    }

    /**
     * Creates a queue in natural order containing the elements of {@code values}. Builds the heap in O(n) time.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public DoubleHeapPriorityQueue(DoubleCollection values) {
        comparator = null;
        heap = values.toDoubleArray();
        size = heap.length;
        heapify();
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
        if (size == heap.length) {
            heap = Arrays.copyOf(heap, size == 0 ? DEFAULT_CAPACITY : size + (size >> 1) + 1);
        }
        siftUp(size++, value);
        return true;
    }

    @Override
    public double firstDouble() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return heap[0];
    }

    @Override
    public double removeFirstDouble() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        double first = heap[0];
        int n = --size;
        if (n > 0) {
            siftDown(0, heap[n]);
        }
        return first;
    }

    @Override
    public DoubleComparator comparator() {
        return comparator;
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
        size = 0;
    }

    @Override
    public void trimToSize() {
        if (size < heap.length) {
            heap = size == 0 ? SharedArrays.DOUBLES_0 : Arrays.copyOf(heap, size);
        }
    }

    @Override
    public DoubleIterator iterator() {
        return new DoubleIterator() {

            private int next;
            private int last = -1;
            private double lastValue;
            private double[] skipped;
            private int skippedCount;
            private boolean fromSkipped;

            @Override
            public boolean hasNext() {
                return next < size || skippedCount > 0;
            }

            @Override
            public double nextDouble() {
                if (next < size) {
                    fromSkipped = false;
                    return lastValue = heap[last = next++];
                }
                if (skippedCount == 0) {
                    throw new NoSuchElementException();
                }
                fromSkipped = true;
                last = 0;
                return lastValue = skipped[--skippedCount];
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                if (fromSkipped) {
                    removeValue(lastValue);
                } else {
                    double moved = heap[size - 1];
                    if (removeAt(last)) {

                        // The last element rose above the cursor, into slots already visited
                        if (skipped == null) {
                            skipped = new double[2];
                        } else if (skippedCount == skipped.length) {
                            skipped = Arrays.copyOf(skipped, skippedCount << 1);
                        }
                        skipped[skippedCount++] = moved;
                    } else {
                        next = last;
                    }
                }
                last = -1;
            }

        };
    }

    @Override
    public void forEach(DoubleConsumer action) {
        double[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            action.accept(heap[i]);
        }
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        double[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test(heap[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        double[] heap = this.heap;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                double e = heap[i];
                if (!filter.test(e)) {
                    heap[kept++] = e;
                }
            }
        } finally {
            if (i < n) {
                System.arraycopy(heap, i, heap, kept, n - i);
                kept += n - i;
            }
            size = kept;
            if (kept != n) {
                heapify();
            }
        }
        return kept != n;
    }

    @Override
    public DoubleStream doubleStream() {
        return Arrays.stream(heap, 0, size);
    }

    @Override
    public double[] toDoubleArray() {
        return Arrays.copyOf(heap, size);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(double value) {
        double[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            if (Double.doubleToLongBits(heap[i]) == Double.doubleToLongBits(value)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Removes the element at {@code index} and fills the gap with the last element. Returns {@code true} if that
     * element moved up past {@code index}.
     */
    private boolean removeAt(int index) {
        int n = --size;
        if (index == n) {
            return false;
        }
        double moved = heap[n];
        return siftDown(index, moved) == index && siftUp(index, moved) != index;
    }

    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            siftDown(i, heap[i]);
        }
    }

    private int siftUp(int index, double value) {
        double[] heap = this.heap;
        DoubleComparator comparator = this.comparator;
        if (comparator == null) {
            while (index > 0) {
                int parent = (index - 1) >>> 1;
                double p = heap[parent];
                if (Double.compare(value, p) >= 0) {
                    break;
                }
                heap[index] = p;
                index = parent;
            }
        } else {
            while (index > 0) {
                int parent = (index - 1) >>> 1;
                double p = heap[parent];
                if (comparator.compare(value, p) >= 0) {
                    break;
                }
                heap[index] = p;
                index = parent;
            }
        }
        heap[index] = value;
        return index;
    }

    private int siftDown(int index, double value) {
        double[] heap = this.heap;
        DoubleComparator comparator = this.comparator;
        int n = size;
        int half = n >>> 1;
        if (comparator == null) {
            while (index < half) {
                int child = (index << 1) + 1;
                double c = heap[child];
                int right = child + 1;
                if (right < n && Double.compare(heap[right], c) < 0) {
                    c = heap[child = right];
                }
                if (Double.compare(value, c) <= 0) {
                    break;
                }
                heap[index] = c;
                index = child;
            }
        } else {
            while (index < half) {
                int child = (index << 1) + 1;
                double c = heap[child];
                int right = child + 1;
                if (right < n && comparator.compare(heap[right], c) < 0) {
                    c = heap[child = right];
                }
                if (comparator.compare(value, c) <= 0) {
                    break;
                }
                heap[index] = c;
                index = child;
            }
        }
        heap[index] = value;
        return index;
    }

}
