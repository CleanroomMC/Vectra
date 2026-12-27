/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.DoubleIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntPredicate;
import com.cleanroommc.vectra.api.multimap.doubles.Double2IntMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntCollection;
import com.cleanroommc.vectra.multimap.doubles.Double2IntListMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2IntSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableDouble2IntMultimap implements Double2IntMultimap, Immutable {

    private static final Double2IntMultimap EMPTY = new ImmutableDouble2IntMultimap(new Double2IntListMultimap());

    private final Double2IntMultimap delegate;

    private ImmutableDouble2IntMultimap(Double2IntMultimap delegate) {
        this.delegate = delegate;
    }

    public static Double2IntMultimap of() {
        return EMPTY;
    }

    public static Double2IntMultimap copyOf(Double2IntMultimap source) {
        if (source instanceof ImmutableDouble2IntMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Double2IntMultimap copy = source.hasDistinctValues()
                ? new Double2IntSetMultimap()
                : new Double2IntListMultimap();
        source.forEach(copy::put);
        return new ImmutableDouble2IntMultimap(copy);
    }

    public static Double2IntMultimap wrap(Double2IntMultimap target) {
        if (target instanceof ImmutableDouble2IntMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableDouble2IntMultimap(target);
    }

    @Override
    public boolean hasDistinctValues() {
        return delegate.hasDistinctValues();
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int keyCount() {
        return delegate.keyCount();
    }

    @Override
    public boolean containsKey(double key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(double key, int value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(double key) {
        return delegate.count(key);
    }

    @Override
    public IntCollection get(double key) {
        return ImmutableIntCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(double key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleIntPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public DoubleStream keyStream() {
        return delegate.keyStream();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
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
