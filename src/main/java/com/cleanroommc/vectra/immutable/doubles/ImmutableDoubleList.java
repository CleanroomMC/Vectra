/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.list.doubles.DoubleList;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.internal.SharedArrays;
import com.cleanroommc.vectra.view.doubles.DoubleListView;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;
import java.util.stream.StreamSupport;

public final class ImmutableDoubleList implements DoubleList, Immutable {

    public static final DoubleList EMPTY = new ImmutableDoubleList(SharedArrays.DOUBLES_0);

    private final double[] elements;

    private ImmutableDoubleList(double[] elements) {
        this.elements = elements;
    }

    public static DoubleList of(double[] values) {
        return values.length == 0 ? EMPTY : new ImmutableDoubleList(values.clone());
    }

    public static DoubleList copyOf(DoubleCollection values) {
        if (values instanceof ImmutableDoubleList) {
            return (DoubleList) values;
        }
        return values.isEmpty() ? EMPTY : new ImmutableDoubleList(values.toDoubleArray());
    }

    @Override
    public int size() {
        return elements.length;
    }

    @Override
    public boolean contains(double value) {
        return indexOf(value) >= 0;
    }

    @Override
    public double get(int index) {
        return elements[Objects.checkIndex(index, elements.length)];
    }

    @Override
    public double set(int index, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean add(double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void add(int index, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(double... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double removeAt(int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int indexOf(double value) {
        double[] elements = this.elements;
        for (int i = 0; i < elements.length; i++) {
            if (Double.doubleToLongBits(elements[i]) == Double.doubleToLongBits(value)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int lastIndexOf(double value) {
        double[] elements = this.elements;
        for (int i = elements.length - 1; i >= 0; i--) {
            if (Double.doubleToLongBits(elements[i]) == Double.doubleToLongBits(value)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public double firstDouble() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[0];
    }

    @Override
    public double lastDouble() {
        if (elements.length == 0) {
            throw new NoSuchElementException();
        }
        return elements[elements.length - 1];
    }

    @Override
    public DoubleIterator iterator() {
        return new DoubleIterator() {

            private int next;

            @Override
            public boolean hasNext() {
                return next < elements.length;
            }

            @Override
            public double nextDouble() {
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
    public void forEach(DoubleConsumer action) {
        for (double e : elements) {
            action.accept(e);
        }
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        for (double e : elements) {
            if (!action.test(e)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public double[] toDoubleArray() {
        return elements.clone();
    }

    @Override
    public DoubleStream doubleStream() {
        return StreamSupport.doubleStream(Spliterators.spliterator(elements, 0, elements.length,
                        Spliterator.ORDERED | Spliterator.NONNULL),
                false);
    }

    @Override
    public List<Double> asList() {
        return new DoubleListView(this);
    }

    @Override
    public boolean equals(Object o) {
        return o == this
                || o instanceof DoubleList other
                        && elements.length == other.size()
                        && Arrays.equals(elements, other.toDoubleArray());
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
