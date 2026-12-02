/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.list.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.list.floats.FloatList;
import com.cleanroommc.vectra.api.trait.Trimmable;
import com.cleanroommc.vectra.internal.ArraySpliterators;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.floats.FloatListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

/**
 * Resizable {@code float[]}-backed {@link FloatList}. Indexed access takes O(1) time.
 * Appending takes amortized O(1) time.
 */
public final class FloatArrayList implements FloatList, Trimmable {

    private static final int DEFAULT_CAPACITY = 10;

    private float[] elements;
    private int size;

    /**
     * Creates an empty list. The backing array is allocated on the first insertion.
     */
    public FloatArrayList() {
        elements = SharedArrays.FLOATS_0;
    }

    /**
     * Creates an empty list with room for {@code capacity} elements before it grows.
     *
     * @param capacity the initial capacity
     * @throws IllegalArgumentException if {@code capacity} is negative
     */
    public FloatArrayList(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Negative capacity: " + capacity);
        }
        elements = capacity == 0 ? SharedArrays.FLOATS_0 : new float[capacity];
    }

    /**
     * Creates a list containing the elements of {@code values}, in iteration order.
     *
     * @param values the collection whose elements to copy
     * @throws NullPointerException if {@code values} is {@code null}
     */
    public FloatArrayList(FloatCollection values) {
        elements = values.toFloatArray();
        size = elements.length;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean contains(float value) {
        return indexOf(value) >= 0;
    }

    @Override
    public float get(int index) {
        Objects.checkIndex(index, size);
        return elements[index];
    }

    @Override
    public float set(int index, float value) {
        Objects.checkIndex(index, size);
        float old = elements[index];
        elements[index] = value;
        return old;
    }

    @Override
    public boolean add(float value) {
        if (size == elements.length) {
            grow();
        }
        elements[size++] = value;
        return true;
    }

    @Override
    public void add(int index, float value) {
        Objects.checkIndex(index, size + 1);
        if (size == elements.length) {
            grow();
        }
        System.arraycopy(elements, index, elements, index + 1, size - index);
        elements[index] = value;
        size++;
    }

    @Override
    public boolean addAll(float... values) {
        int n = values.length;
        if (size + n > elements.length) {
            elements = Arrays.copyOf(elements, Math.max(size + n, elements.length + (elements.length >> 1) + 1));
        }
        System.arraycopy(values, 0, elements, size, n);
        size += n;
        return n != 0;
    }

    @Override
    public float removeAt(int index) {
        Objects.checkIndex(index, size);
        float old = elements[index];
        System.arraycopy(elements, index + 1, elements, index, --size - index);
        return old;
    }

    @Override
    public boolean removeValue(float value) {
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
            elements = size == 0 ? SharedArrays.FLOATS_0 : Arrays.copyOf(elements, size);
        }
    }

    @Override
    public int indexOf(float value) {
        float[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            if (Float.floatToIntBits(elements[i]) == Float.floatToIntBits(value)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(float value) {
        float[] elements = this.elements;
        for (int i = size - 1; i >= 0; i--) {
            if (Float.floatToIntBits(elements[i]) == Float.floatToIntBits(value)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public float firstFloat() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[0];
    }

    @Override
    public float lastFloat() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return elements[size - 1];
    }

    @Override
    public FloatIterator iterator() {
        return new FloatIterator() {

            private int next;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next < size;
            }

            @Override
            public float nextFloat() {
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
    public void forEach(FloatConsumer action) {
        float[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            action.accept(elements[i]);
        }
    }

    @Override
    public boolean forEachWhile(FloatPredicate action) {
        float[] elements = this.elements;
        for (int i = 0, n = size; i < n; i++) {
            if (!action.test(elements[i])) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean removeIf(FloatPredicate filter) {
        float[] elements = this.elements;
        int n = size;
        int kept = 0;
        int i = 0;
        try {
            for (; i < n; i++) {
                float e = elements[i];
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
    public float[] toFloatArray() {
        return Arrays.copyOf(elements, size);
    }

    @Override
    public DoubleStream doubleStream() {
        return StreamSupport.doubleStream(ArraySpliterators.spliterator(elements, 0, size,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Float> asList() {
        return new FloatListView(this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof FloatList other) || size != other.size()) {
            return false;
        }

        // A concurrent list can change size after the check
        float[] theirs = other.toFloatArray();
        return Arrays.equals(elements, 0, size, theirs, 0, theirs.length);
    }

    @Override
    public int hashCode() {
        int h = 1;
        for (int i = 0; i < size; i++) {
            h = 31 * h + Float.hashCode(elements[i]);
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
