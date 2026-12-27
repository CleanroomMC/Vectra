/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.DoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoublePredicate;
import com.cleanroommc.vectra.api.multimap.doubles.Double2DoubleMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.multimap.doubles.Double2DoubleListMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2DoubleSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableDouble2DoubleMultimap implements Double2DoubleMultimap, Immutable {

    private static final Double2DoubleMultimap EMPTY = new ImmutableDouble2DoubleMultimap(new Double2DoubleListMultimap());

    private final Double2DoubleMultimap delegate;

    private ImmutableDouble2DoubleMultimap(Double2DoubleMultimap delegate) {
        this.delegate = delegate;
    }

    public static Double2DoubleMultimap of() {
        return EMPTY;
    }

    public static Double2DoubleMultimap copyOf(Double2DoubleMultimap source) {
        if (source instanceof ImmutableDouble2DoubleMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Double2DoubleMultimap copy = source.hasDistinctValues()
                ? new Double2DoubleSetMultimap()
                : new Double2DoubleListMultimap();
        source.forEach(copy::put);
        return new ImmutableDouble2DoubleMultimap(copy);
    }

    public static Double2DoubleMultimap wrap(Double2DoubleMultimap target) {
        if (target instanceof ImmutableDouble2DoubleMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableDouble2DoubleMultimap(target);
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
    public boolean containsEntry(double key, double value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(double key) {
        return delegate.count(key);
    }

    @Override
    public DoubleCollection get(double key) {
        return ImmutableDoubleCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(double key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleDoublePredicate filter) {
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
