/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.api.queue.shorts.ShortPriorityQueue;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

/**
 * {@link ShortPriorityQueue} for repeatedly removing the highest-priority element. The binary heap
 * keeps that element at the root. {@link #add} takes amortized O(log n) time,
 * {@link #removeFirstShort()} takes O(log n) time and {@link #firstShort()} takes O(1) time.
 * Natural ordering compares values directly without a comparator.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 */
public final class ShortHeapPriorityQueue implements ShortPriorityQueue, Trimmable {

    private static final int DEFAULT_CAPACITY = 16;

    private final ShortComparator comparator;

    private short[] heap;
    private int size;

    /**
     * Creates an empty queue in natural order.
     */
    public ShortHeapPriorityQueue() {
        this(0, null);
    }

    /**
     * Creates an empty queue ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for the natural order
     */
    public ShortHeapPriorityQueue(ShortComparator comparator) {
        this(0, comparator);
    }

    /**
     * Creates an empty queue ordered by {@code comparator}, with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @param comparator the order, or {@code null} for the natural order
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public ShortHeapPriorityQueue(int capacity, ShortComparator comparator) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        this.comparator = comparator;
        heap = capacity == 0 ? SharedArrays.SHORTS_0 : new short[capacity];
    }

    /**
     * Creates a queue in natural order containing the elements of {@code values}. Builds the heap in O(n) time.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public ShortHeapPriorityQueue(ShortCollection values) {
        comparator = null;
        heap = values.toShortArray();
        size = heap.length;
        heapify();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(short value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean add(short value) {
        if (size == heap.length) {
            heap = Arrays.copyOf(heap, size == 0 ? DEFAULT_CAPACITY : size + (size >> 1) + 1);
        }
        siftUp(size++, value);
        return true;
    }

    @Override
    public short firstShort() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return heap[0];
    }

    @Override
    public short removeFirstShort() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        short first = heap[0];
        int n = --size;
        if (n > 0) {
            siftDown(0, heap[n]);
        }
        return first;
    }

    @Override
    public ShortComparator comparator() {
        return comparator;
    }

    @Override
    public boolean removeValue(short value) {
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
            heap = size == 0 ? SharedArrays.SHORTS_0 : Arrays.copyOf(heap, size);
        }
    }

    @Override
    public ShortIterator iterator() {
        return new ShortIterator() {

            private int next;
            private int last = -1;
            private short lastValue;
            private short[] skipped;
            private int skippedCount;
            private boolean fromSkipped;

            @Override
            public boolean hasNext() {
                return next < size || skippedCount > 0;
            }

            @Override
            public short nextShort() {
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
                    short moved = heap[size - 1];
                    if (removeAt(last)) {

                        // The last element rose above the cursor, into slots already visited
                        if (skipped == null) {
                            skipped = new short[2];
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
    public void forEach(ShortConsumer action) {
        short[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            action.accept(heap[i]);
        }
    }

    @Override
    public boolean forEachWhile(ShortPredicate action) {
        short[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test(heap[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(ShortPredicate filter) {
        short[] heap = this.heap;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                short e = heap[i];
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
    public IntStream intStream() {
        return ArraySpliterators.stream(heap, 0, size);
    }

    @Override
    public short[] toShortArray() {
        return Arrays.copyOf(heap, size);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(short value) {
        short[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            if (heap[i] == value) {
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
        short moved = heap[n];
        return siftDown(index, moved) == index && siftUp(index, moved) != index;
    }

    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            siftDown(i, heap[i]);
        }
    }

    private int siftUp(int index, short value) {
        short[] heap = this.heap;
        ShortComparator comparator = this.comparator;
        if (comparator == null) {
            while (index > 0) {
                int parent = (index - 1) >>> 1;
                short p = heap[parent];
                if (value >= p) {
                    break;
                }
                heap[index] = p;
                index = parent;
            }
        } else {
            while (index > 0) {
                int parent = (index - 1) >>> 1;
                short p = heap[parent];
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

    private int siftDown(int index, short value) {
        short[] heap = this.heap;
        ShortComparator comparator = this.comparator;
        int n = size;
        int half = n >>> 1;
        if (comparator == null) {
            while (index < half) {
                int child = (index << 1) + 1;
                short c = heap[child];
                int right = child + 1;
                if (right < n && heap[right] < c) {
                    c = heap[child = right];
                }
                if (value <= c) {
                    break;
                }
                heap[index] = c;
                index = child;
            }
        } else {
            while (index < half) {
                int child = (index << 1) + 1;
                short c = heap[child];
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
