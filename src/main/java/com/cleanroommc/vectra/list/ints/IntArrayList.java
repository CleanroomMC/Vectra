/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.list.ints.IntList;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.ints.IntListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/**
 * Resizable {@code int[]}-backed {@link IntList}. Indexed access takes O(1) time.
 * Appending takes amortized O(1) time.
 */
public final class IntArrayList implements IntList, Trimmable {

    private static final int DEFAULT_CAPACITY = 10;

    private int[] elements;
    private int size;

    /**
     * Creates an empty list. The backing array is allocated on the first insertion.
     */
    public IntArrayList() {
        elements = SharedArrays.INTS_0;
    }

    /**
     * Creates an empty list with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public IntArrayList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        elements = capacity == 0 ? SharedArrays.INTS_0 : new int[capacity];
    }

    /**
     * Creates a list containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public IntArrayList(IntCollection values) {
        elements = values.toIntArray();
        size = elements.length;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(int value) {
        return indexOf(value) >= 0;
    }

    @Override
    public int get(int index) {
        Objects.checkIndex(index, size);
        return elements[index];
    }

    @Override
    public int set(int index, int value) {
        Objects.checkIndex(index, size);
        int old = elements[index];
        elements[index] = value;
        return old;
    }

    @Override
    public boolean add(int value) {
        if (size == elements.length) {
            grow();
        }
        elements[size++] = value;
        return true;
    }

    @Override
    public void add(int index, int value) {
        Objects.checkIndex(index, size + 1);
        if (size == elements.length) {
            grow();
        }
        System.arraycopy(elements, index, elements, index + 1, size - index);
        elements[index] = value;
        size++;
    }

    @Override
    public boolean addAll(int... values) {
        int n = values.length;
        if (size + n > elements.length) {
            elements = Arrays.copyOf(elements, Math.max(size + n, elements.length + (elements.length >> 1) + 1));
        }
        System.arraycopy(values, 0, elements, size, n);
        size += n;
        return n != 0;
    }

    @Override
    public int removeAt(int index) {
        Objects.checkIndex(index, size);
        int old = elements[index];
        System.arraycopy(elements, index + 1, elements, index, --size - index);
        return old;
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
        size = 0;
    }

    @Override
    public void trimToSize() {
        if (size < elements.length) {
            elements = size == 0 ? SharedArrays.INTS_0 : Arrays.copyOf(elements, size);
        }
    }

    @Override
    public int indexOf(int value) {
        int[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(int value) {
        int[] elements = this.elements;
        for (int i = size - 1; i >= 0; i--) {
            if (elements[i] == value) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int firstInt() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[0];
    }

    @Override
    public int lastInt() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[size - 1];
    }

    @Override
    public IntIterator iterator() {
        return new IntIterator() {

            private int next;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public int nextInt() {
                if (next >= size) {
                    throw new NoSuchElementException();
                }
                return elements[last = next++];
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
        for (int i = 0, n = size; i < n; i++) {
            action.accept(elements[i]);
        }
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
        int[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test(elements[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        int[] elements = this.elements;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                int e = elements[i];
                if (!filter.test(e)) {
                    elements[kept++] = e;
                }
            }
        } finally {
            if (i < n) {
                System.arraycopy(elements, i, elements, kept, n - i);
                kept += n - i;
            }
            size = kept;
        }
        return kept != n;
    }

    @Override
    public int[] toIntArray() {
        return Arrays.copyOf(elements, size);
    }

    @Override
    public IntStream intStream() {
        return StreamSupport.intStream(Spliterators.spliterator(elements, 0, size,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Integer> asList() {
        return new IntListView(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof IntList other) || size != other.size()) {
            return false;
        }

        // A concurrent list can change size after the check
        int[] theirs = other.toIntArray();
        return Arrays.equals(elements, 0, size, theirs, 0, theirs.length);
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (int i = 0; i < size; i++) {
            h = 31 * h + elements[i];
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
            sb.append(elements[i]);
        }
        return sb.append(']').toString();
    }

    private void grow() {
        int length = elements.length;
        elements = Arrays.copyOf(elements, length == 0 ? DEFAULT_CAPACITY : length + (length >> 1) + 1);
    }

}
