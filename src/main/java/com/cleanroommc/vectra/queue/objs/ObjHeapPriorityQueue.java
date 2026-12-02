/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.queue.objs;

import com.cleanroommc.vectra.api.collection.objs.ObjCollection;
import com.cleanroommc.vectra.api.queue.objs.ObjPriorityQueue;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.Contracts;
import com.cleanroommc.vectra.internal.SharedArrays;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/**
 * {@link ObjPriorityQueue} for repeatedly removing the highest-priority element. The binary heap
 * keeps that element at the root. {@link #add} takes amortized O(log n) time,
 * {@link #removeFirst()} takes O(log n) time and {@link #first()} takes O(1) time.
 * Elements must not be {@code null}.
 *
 * <p>The backing array is allocated on the first insertion unless a capacity is given.
 *
 * @param <E> the element type
 */
@SuppressWarnings("unchecked")
public final class ObjHeapPriorityQueue<E> implements ObjPriorityQueue<E>, Trimmable {

    private static final int DEFAULT_CAPACITY = 16;

    private final Comparator<? super E> comparator;

    private Object[] heap;
    private int size;

    /**
     * Creates an empty queue in natural order.
     */
    public ObjHeapPriorityQueue() {
        this(0, null);
    }

    /**
     * Creates an empty queue ordered by {@code comparator}.
     *
     * @param comparator the order, or {@code null} for the natural order
     */
    public ObjHeapPriorityQueue(Comparator<? super E> comparator) {
        this(0, comparator);
    }

    /**
     * Creates an empty queue ordered by {@code comparator}, with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @param comparator the order, or {@code null} for the natural order
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public ObjHeapPriorityQueue(int capacity, Comparator<? super E> comparator) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        this.comparator = comparator;
        heap = capacity == 0 ? SharedArrays.OBJS_0 : new Object[capacity];
    }

    /**
     * Creates a queue in natural order containing the elements of {@code values}. Builds the heap in O(n) time.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is or contains {@code null}
     */
    public ObjHeapPriorityQueue(ObjCollection<? extends E> values) {
        comparator = null;
        heap = values.toArray();
        for (Object e : heap) {
            Objects.requireNonNull(e);
        }
        size = heap.length;
        heapify();
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(E value) {
        return indexOf(value) >= 0;
    }

    @Override
    public boolean add(E value) {
        Objects.requireNonNull(value);
        if (size == heap.length) {
            heap = Arrays.copyOf(heap, size == 0 ? DEFAULT_CAPACITY : size + (size >> 1) + 1);
        }
        siftUp(size++, value);
        return true;
    }

    @Override
    public E first() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (E) heap[0];
    }

    @Override
    public E removeFirst() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        E first = (E) heap[0];
        int n = --size;
        Object moved = heap[n];
        heap[n] = null;
        if (n > 0) {
            siftDown(0, moved);
        }
        return first;
    }

    @Override
    public Comparator<? super E> comparator() {
        return comparator;
    }

    @Override
    public boolean remove(E value) {
        int index = indexOf(value);
        if (index < 0) {
            return false;
        }
        removeAt(index);
        return true;
    }

    @Override
    public void clear() {
        Arrays.fill(heap, 0, size, null);
        size = 0;
    }

    @Override
    public void trimToSize() {
        if (size < heap.length) {
            heap = size == 0 ? SharedArrays.OBJS_0 : Arrays.copyOf(heap, size);
        }
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {

            private int next;
            private int last = -1;
            private Object lastValue;
            private Object[] skipped;
            private int skippedCount;
            private boolean fromSkipped;

            @Override
            public boolean hasNext() {
                return next < size || skippedCount > 0;
            }

            @Override
            public E next() {
                if (next < size) {
                    fromSkipped = false;
                    return (E) (lastValue = heap[last = next++]);
                }
                if (skippedCount == 0) {
                    throw new NoSuchElementException();
                }
                fromSkipped = true;
                last = 0;
                lastValue = skipped[--skippedCount];
                skipped[skippedCount] = null;
                return (E) lastValue;
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                if (fromSkipped) {
                    removeEq(lastValue);
                } else {
                    Object moved = heap[size - 1];
                    if (removeAt(last)) {

                        // The last element rose above the cursor, into slots already visited
                        if (skipped == null) {
                            skipped = new Object[2];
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
    public void forEach(Consumer<? super E> action) {
        Object[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            action.accept((E) heap[i]);
        }
    }

    @Override
    public boolean forEachWhile(Predicate<? super E> action) {
        Object[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test((E) heap[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(Predicate<? super E> filter) {
        Object[] heap = this.heap;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                Object e = heap[i];
                if (!filter.test((E) e)) {
                    heap[kept++] = e;
                }
            }
        } finally {
            if (i < n) {
                System.arraycopy(heap, i, heap, kept, n - i);
                kept += n - i;
            }
            Arrays.fill(heap, kept, n, null);
            size = kept;
            if (kept != n) {
                heapify();
            }
        }
        return kept != n;
    }

    @Override
    public Stream<E> stream() {
        return (Stream<E>) Arrays.stream(heap, 0, size);
    }

    @Override
    public Object[] toArray() {
        return Arrays.copyOf(heap, size);
    }

    @Override
    public String toString() {
        return Contracts.toString(this);
    }

    private int indexOf(E value) {
        Object[] heap = this.heap;
        for (int i = 0, n = size; i < n; i++) {
            if (value.equals(heap[i])) {
                return i;
            }
        }
        return -1;
    }

    private void removeEq(Object value) {
        for (int i = 0; i < size; i++) {
            if (heap[i] == value) {
                removeAt(i);
                return;
            }
        }
    }

    /**
     * Removes the element at {@code index} and fills the gap with the last element. Returns {@code true} if that
     * element moved up past {@code index}.
     */
    private boolean removeAt(int index) {
        int n = --size;
        Object moved = heap[n];
        heap[n] = null;
        if (index == n) {
            return false;
        }
        return siftDown(index, moved) == index && siftUp(index, moved) != index;
    }

    private void heapify() {
        for (int i = (size >>> 1) - 1; i >= 0; i--) {
            siftDown(i, heap[i]);
        }
    }

    private int siftUp(int index, Object value) {
        Object[] heap = this.heap;
        Comparator<? super E> comparator = this.comparator;
        if (comparator == null) {
            Comparable<? super E> key = (Comparable<? super E>) value;
            while (index > 0) {
                int parent = (index - 1) >>> 1;
                Object p = heap[parent];
                if (key.compareTo((E) p) >= 0) {
                    break;
                }
                heap[index] = p;
                index = parent;
            }
        } else {
            while (index > 0) {
                int parent = (index - 1) >>> 1;
                Object p = heap[parent];
                if (comparator.compare((E) value, (E) p) >= 0) {
                    break;
                }
                heap[index] = p;
                index = parent;
            }
        }
        heap[index] = value;
        return index;
    }

    private int siftDown(int index, Object value) {
        Object[] heap = this.heap;
        Comparator<? super E> comparator = this.comparator;
        int n = size;
        int half = n >>> 1;
        if (comparator == null) {
            Comparable<? super E> key = (Comparable<? super E>) value;
            while (index < half) {
                int child = (index << 1) + 1;
                Object c = heap[child];
                int right = child + 1;
                if (right < n && ((Comparable<? super E>) heap[right]).compareTo((E) c) < 0) {
                    c = heap[child = right];
                }
                if (key.compareTo((E) c) <= 0) {
                    break;
                }
                heap[index] = c;
                index = child;
            }
        } else {
            while (index < half) {
                int child = (index << 1) + 1;
                Object c = heap[child];
                int right = child + 1;
                if (right < n && comparator.compare((E) heap[right], (E) c) < 0) {
                    c = heap[child = right];
                }
                if (comparator.compare((E) value, (E) c) <= 0) {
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
