/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.DoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatPredicate;
import com.cleanroommc.vectra.api.multimap.doubles.Double2FloatMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatCollection;
import com.cleanroommc.vectra.multimap.doubles.Double2FloatListMultimap;
import com.cleanroommc.vectra.multimap.doubles.Double2FloatSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableDouble2FloatMultimap implements Double2FloatMultimap, Immutable {

    private static final Double2FloatMultimap EMPTY = new ImmutableDouble2FloatMultimap(new Double2FloatListMultimap());

    private final Double2FloatMultimap delegate;

    private ImmutableDouble2FloatMultimap(Double2FloatMultimap delegate) {
        this.delegate = delegate;
    }

    public static Double2FloatMultimap of() {
        return EMPTY;
    }

    public static Double2FloatMultimap copyOf(Double2FloatMultimap source) {
        if (source instanceof ImmutableDouble2FloatMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Double2FloatMultimap copy = source.hasDistinctValues()
                ? new Double2FloatSetMultimap()
                : new Double2FloatListMultimap();
        source.forEach(copy::put);
        return new ImmutableDouble2FloatMultimap(copy);
    }

    public static Double2FloatMultimap wrap(Double2FloatMultimap target) {
        if (target instanceof ImmutableDouble2FloatMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableDouble2FloatMultimap(target);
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
    public boolean containsEntry(double key, float value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(double key) {
        return delegate.count(key);
    }

    @Override
    public FloatCollection get(double key) {
        return ImmutableFloatCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(double key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(double key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(DoubleFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(DoubleFloatPredicate filter) {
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
