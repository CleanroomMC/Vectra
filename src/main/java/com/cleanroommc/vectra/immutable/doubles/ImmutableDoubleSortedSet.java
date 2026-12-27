/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.collection.doubles.DoubleIterator;
import com.cleanroommc.vectra.api.function.DoubleComparator;
import com.cleanroommc.vectra.api.set.doubles.DoubleSortedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.doubles.DoubleTreeSet;

import java.util.Collections;
import java.util.Set;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;

public final class ImmutableDoubleSortedSet implements DoubleSortedSet, Immutable {

    private final DoubleSortedSet delegate;

    private ImmutableDoubleSortedSet(DoubleSortedSet delegate) {
        this.delegate = delegate;
    }

    public static DoubleSortedSet of() {
        return new ImmutableDoubleSortedSet(new DoubleTreeSet());
    }

    public static DoubleSortedSet copyOf(DoubleCollection source) {
        if (source instanceof ImmutableDoubleSortedSet immutable) {
            return immutable;
        }
        DoubleTreeSet copy = new DoubleTreeSet(source instanceof DoubleSortedSet ordered ? ordered.comparator() : null);
        copy.addAll(source);
        return new ImmutableDoubleSortedSet(copy);
    }

    public static DoubleSortedSet wrap(DoubleSortedSet target) {
        if (target instanceof ImmutableDoubleSortedSet) {
            return target;
        }
        return new ImmutableDoubleSortedSet(target);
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
    public Set<Double> asSet() {
        return Collections.unmodifiableSet(delegate.asSet());
    }

    @Override
    public double firstDouble() {
        return delegate.firstDouble();
    }

    @Override
    public double lastDouble() {
        return delegate.lastDouble();
    }

    @Override
    public double removeFirstDouble() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double removeLastDouble() {
        throw new UnsupportedOperationException();
    }

    @Override
    public double floor(double value, double fallback) {
        return delegate.floor(value, fallback);
    }

    @Override
    public double ceiling(double value, double fallback) {
        return delegate.ceiling(value, fallback);
    }

    @Override
    public double lower(double value, double fallback) {
        return delegate.lower(value, fallback);
    }

    @Override
    public double higher(double value, double fallback) {
        return delegate.higher(value, fallback);
    }

    @Override
    public DoubleComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public DoubleSortedSet reversed() {
        return new ImmutableDoubleSortedSet(delegate.reversed());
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
