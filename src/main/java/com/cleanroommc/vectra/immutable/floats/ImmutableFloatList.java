/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.list.floats.FloatList;
import com.cleanroommc.vectra.api.trait.Immutable;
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

public final class ImmutableFloatList implements FloatList, Immutable {

    public static final FloatList EMPTY = new ImmutableFloatList(SharedArrays.FLOATS_0);

    private final float[] elements;

    private ImmutableFloatList(float[] elements) {
        this.elements = elements;
    }

    public static FloatList of(float[] values) {
        return values.length == 0 ? EMPTY : new ImmutableFloatList(values.clone());
    }

    public static FloatList copyOf(FloatCollection values) {
        if (values instanceof ImmutableFloatList) {
            return (FloatList) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableFloatList(values.toFloatArray());
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean contains(float value) {
        return indexOf(value) >= 0;
    }

    @Override
    public float get(int index) {
        return elements[Objects.checkIndex(index, elements.length)];
    }

    @Override
    public float set(int index, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(float... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float removeAt(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(FloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int indexOf(float value) {
        float[] elements = this.elements;
        for (int i = 0; i < elements.length; i++) {
            if (Float.floatToIntBits(elements[i]) == Float.floatToIntBits(value)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(float value) {
        float[] elements = this.elements;
        for (int i = elements.length - 1; i >= 0; i--) {
            if (Float.floatToIntBits(elements[i]) == Float.floatToIntBits(value)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public float firstFloat() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[0];
    }

    @Override
    public float lastFloat() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[elements.length - 1];
    }

    @Override
    public FloatIterator iterator() {
        return new FloatIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < elements.length;
            }

            @Override
            public float nextFloat() {
                if (next >= elements.length) {
                    throw new NoSuchElementException();
                }
                return elements[next++];
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(FloatConsumer action) {
        for (float e : elements) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(FloatPredicate action) {
        for (float e : elements) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public float[] toFloatArray() {
        return elements.clone();
    }

    @Override
    public DoubleStream doubleStream() {
        return StreamSupport.doubleStream(ArraySpliterators.spliterator(elements, 0, elements.length,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Float> asList() {
        return new FloatListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof FloatList other
                        && elements.length == other.size()
                        && Arrays.equals(elements, other.toFloatArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(elements);
    }

    @Override
    public String toString() {
        return Arrays.toString(elements);
    }

}
