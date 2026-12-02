/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.view.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.list.doubles.DoubleList;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

/**
 * Live reverse-order view of an {@link DoubleList}. Writes go through to the backing list.
 */
public final class ReversedDoubleList implements DoubleList {

    private final DoubleList list;

    public ReversedDoubleList(DoubleList list) {
        this.list = list;
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public boolean contains(double value) {
        return list.contains(value);
    }

    @Override
    public double get(int index) {
        return list.get(flip(index));
    }

    @Override
    public double set(int index, double value) {
        return list.set(flip(index), value);
    }

    @Override
    public boolean add(double value) {
        list.add(0, value);
        return true;
    }

    @Override
    public void add(int index, double value) {
        list.add(list.size() - index, value);
    }

    @Override
    public double removeAt(int index) {
        return list.removeAt(flip(index));
    }

    @Override
    public boolean removeValue(double value) {
        int index = list.lastIndexOf(value);
        if (index < 0) {
            return false;
        }
        list.removeAt(index);
        return true;
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        return list.removeIf(filter);
    }

    @Override
    public void clear() {
        list.clear();
    }

    @Override
    public int indexOf(double value) {
        int index = list.lastIndexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public int lastIndexOf(double value) {
        int index = list.indexOf(value);
        return index < 0 ? -1 : flip(index);
    }

    @Override
    public double firstDouble() {
        return list.lastDouble();
    }

    @Override
    public double lastDouble() {
        return list.firstDouble();
    }

    @Override
    public DoubleIterator iterator() {
        return new DoubleIterator() {

            private int next = list.size() - 1;
            private int last = -1;

            @Override
            public boolean hasNext() {
                return next >= 0;
            }

            @Override
            public double nextDouble() {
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
    public void forEach(DoubleConsumer action) {
        for (int i = list.size() - 1; i >= 0; i--) {
            action.accept(list.get(i));
        }
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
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
    public double[] toDoubleArray() {
        double[] values = list.toDoubleArray();
        for (int i = 0, j = values.length - 1; i < j; i++,j--) {
            double value = values[i];
            values[i] = values[j];
            values[j] = value;
        }
        return values;
    }

    @Override
    public List<Double> asList() {
        return new DoubleListView(this);
    }

    @Override
    public DoubleList reversed() {
        return list;
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof DoubleList other
                        && size() == other.size()
                        && Arrays.equals(toDoubleArray(), other.toDoubleArray());
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(toDoubleArray());
    }

    @Override
    public String toString() {
        return Arrays.toString(toDoubleArray());
    }

    private int flip(int index) {
        return list.size() - 1 - index;
    }

}
