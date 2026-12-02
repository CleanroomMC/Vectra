/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.collection.chars.CharIterator;
import com.cleanroommc.vectra.api.function.CharComparator;
import com.cleanroommc.vectra.api.function.CharConsumer;
import com.cleanroommc.vectra.api.function.CharPredicate;
import com.cleanroommc.vectra.api.queue.chars.CharPriorityQueue;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;

/**
 * {@link CharPriorityQueue} for repeatedly removing the highest-priority element. The binary heap
 * keeps that element at the root. {@link #add} takes amortized O(log n) time,
 * {@link #removeFirstChar()} takes O(log n) time and {@link #firstChar()} takes O(1) time.
 * Natural ordering compares values directly without a comparator.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 */
public final class CharHeapPriorityQueue implements CharPriorityQueue, Trimmable {

    private static final int DEFAULT_CAPACITY = 16;

    private final CharComparator comparator;

    private char[] heap;
    private int size;

    /**
     * Creates an empty queue in natural order.
     */
    public CharHeapPriorityQueue() {
        this(0, null);
    }

    /**
     * Creates an empty queue ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for the natural order
     */
    public CharHeapPriorityQueue(CharComparator comparator) {
        this(0, comparator);
    }

    /**
     * Creates an empty queue ordered by {@code comparator}, with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @param comparator the order, or {@code null} for the natural order
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public CharHeapPriorityQueue(int capacity, CharComparator comparator) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        this.comparator = comparator;
        heap = capacity == 0 ? SharedArrays.CHARS_0 : new char[capacity];
    }

    /**
     * Creates a queue in natural order containing the elements of {@code values}. Builds the heap in O(n) time.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public CharHeapPriorityQueue(CharCollection values) {
        comparator = null;
        heap = values.toCharArray();
        size = heap.length;
        heapify();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(char value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean add(char value) {
        if (size == heap.length) {
            heap = Arrays.copyOf(heap, size == 0 ? DEFAULT_CAPACITY : size + (size >> 1) + 1);
        }
        siftUp(size++, value);
        return true;
    }

    @Override
    public char firstChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return heap[0];
    }

    @Override
    public char removeFirstChar() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        char first = heap[0];
        int n = --size;
        if (n > 0) {
            siftDown(0, heap[n]);
        }
        return first;
    }

    @Override
    public CharComparator comparator() {
        return comparator;
    }

    @Override
    public boolean removeValue(char value) {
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
            heap = size == 0 ? SharedArrays.CHARS_0 : Arrays.copyOf(heap, size);
        }
    }

    @Override
    public CharIterator iterator() {
        return new CharIterator() {

            private int next;
            private int last = -1;
            private char lastValue;
            private char[] skipped;
            private int skippedCount;
            private boolean fromSkipped;

            @Override
            public boolean hasNext() {
                return next < size || skippedCount > 0;
            }

            @Override
            public char nextChar() {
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
                    char moved = heap[size - 1];
                    if (removeAt(last)) {

                        // The last element rose above the cursor, into slots already visited
                        if (skipped == null) {
                            skipped = new char[2];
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
    public void forEach(CharConsumer action) {
        char[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            action.accept(heap[i]);
        }
    }

    @Override
    public boolean forEachWhile(CharPredicate action) {
        char[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test(heap[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(CharPredicate filter) {
        char[] heap = this.heap;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                char e = heap[i];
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
    public char[] toCharArray() {
        return Arrays.copyOf(heap, size);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(char value) {
        char[] heap = this.heap;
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
        char moved = heap[n];
        return siftDown(index, moved) == index && siftUp(index, moved) != index;
    }

    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            siftDown(i, heap[i]);
        }
    }

    private int siftUp(int index, char value) {
        char[] heap = this.heap;
        CharComparator comparator = this.comparator;
        if (comparator == null) {
            while (index > 0) {
                int parent = (index - 1) >>> 1;
                char p = heap[parent];
                if (value >= p) {
                    break;
                }
                heap[index] = p;
                index = parent;
            }
        } else {
            while (index > 0) {
                int parent = (index - 1) >>> 1;
                char p = heap[parent];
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

    private int siftDown(int index, char value) {
        char[] heap = this.heap;
        CharComparator comparator = this.comparator;
        int n = size;
        int half = n >>> 1;
        if (comparator == null) {
            while (index < half) {
                int child = (index << 1) + 1;
                char c = heap[child];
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
                char c = heap[child];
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
