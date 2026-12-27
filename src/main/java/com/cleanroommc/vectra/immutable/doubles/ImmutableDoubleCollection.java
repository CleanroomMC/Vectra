/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.list.doubles.DoubleArrayList;

import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;

public final class ImmutableDoubleCollection implements DoubleCollection, Immutable {

    private static final DoubleCollection EMPTY = new ImmutableDoubleCollection(new DoubleArrayList());

    private final DoubleCollection delegate;

    private ImmutableDoubleCollection(DoubleCollection delegate) {
        this.delegate = delegate;
    }

    public static DoubleCollection of() {
        return EMPTY;
    }

    public static DoubleCollection copyOf(DoubleCollection source) {
        if (source instanceof ImmutableDoubleCollection immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableDoubleCollection(new DoubleArrayList(source));
    }

    public static DoubleCollection wrap(DoubleCollection target) {
        if (target instanceof ImmutableDoubleCollection) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleCollection(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(double value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(double... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(DoubleCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleIterator iterator() {
        DoubleIterator it = delegate.iterator();
        return new DoubleIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public double nextDouble() {
                return it.nextDouble();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(DoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoublePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(DoubleCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(double... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(DoubleCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(double... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream doubleStream() {
        return delegate.doubleStream();
    }

    @Override
    public double[] toDoubleArray() {
        return delegate.toDoubleArray();
    }

    @Override
    public boolean equals(Object o) {
        return o == this || delegate.equals(o);
    }

    @Override
    public int hashCode() {
        return delegate.hashCode();
    }

    @Override
    public String toString() {
        return delegate.toString();
    }

}
