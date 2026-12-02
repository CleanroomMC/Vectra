/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatIterator;
import com.cleanroommc.vectra.api.function.FloatConsumer;
import com.cleanroommc.vectra.api.function.FloatPredicate;
import com.cleanroommc.vectra.api.list.floats.FloatList;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * Live reverse-order view of an {@link FloatList}. Writes go through to the backing list.
 */
public final class ReversedFloatList implements FloatList {

    private final FloatList list;

    public ReversedFloatList(FloatList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean contains(float value) {
        return list.contains(value);
    }

    @Override
    public float get(int index) {
        return list.get(flip(index));
    }

    @Override
    public float set(int index, float value) {
        return list.set(flip(index), value);
    }

    @Override
    public boolean add(float value) {
        list.add(0, value);
        return true;
    }

    @Override
    public void add(int index, float value) {
        list.add(list.size() - index, value);
    }

    @Override
    public float removeAt(int index) {
        return list.removeAt(flip(index));
    }

    @Override
    public boolean removeValue(float value) {
        int index = list.lastIndexOf(value);
        if (index < 0) {
            return false;
        }
        list.removeAt(index);
        return true;
    }

    @Override
    public boolean removeIf(FloatPredicate filter) {
        return list.removeIf(filter);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int indexOf(float value) {
        int index = list.lastIndexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public int lastIndexOf(float value) {
        int index = list.indexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public float firstFloat() {
        return list.lastFloat();
    }

    @Override
    public float lastFloat() {
        return list.firstFloat();
    }

    @Override
    public FloatIterator iterator() {
        return new FloatIterator() {

            private int next = list.size() - 1;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public float nextFloat() {
                if (next < 0) {
                    throw new NoSuchElementException();
                }
                return list.get(last = next--);
            }

            @Override
            public void remove() {
                if (last < 0) {
                    throw new IllegalStateException();
                }
                list.removeAt(last);
                last = -1;
            }

        };
    }

    @Override
    public void forEach(FloatConsumer action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            action.accept(list.get(i));
        }
    }

    @Override
    public boolean forEachWhile(FloatPredicate action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            if (!action.test(list.get(i))) {
                return false;
            }
        }
        return true;
    }

    @Override
    public DoubleStream doubleStream() {
        int last = list.size() - 1;
        return IntStream.rangeClosed(0, last).mapToDouble(i -> list.get(last - i));
    }

    @Override
    public float[] toFloatArray() {
        float[] values = list.toFloatArray();
        for (int i = 0, j = values.length - 1; i < j; i++,j--) {
            float value = values[i];
            values[i] = values[j];
            values[j] = value;
        }
        return values;
    }

    @Override
    public List<Float> asList() {
        return new FloatListView(this);
    }

    @Override
    public FloatList reversed() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof FloatList other
                        && size() == other.size()
                        && Arrays.equals(toFloatArray(), other.toFloatArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toFloatArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toFloatArray());
    }

    private int flip(int index) {
        return list.size() - 1 - index;
    }

}
