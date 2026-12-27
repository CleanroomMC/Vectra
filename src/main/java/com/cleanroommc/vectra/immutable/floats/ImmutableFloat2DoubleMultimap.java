/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.FloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatDoublePredicate;
import com.cleanroommc.vectra.api.multimap.floats.Float2DoubleMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleCollection;
import com.cleanroommc.vectra.multimap.floats.Float2DoubleListMultimap;
import com.cleanroommc.vectra.multimap.floats.Float2DoubleSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableFloat2DoubleMultimap implements Float2DoubleMultimap, Immutable {

    private static final Float2DoubleMultimap EMPTY = new ImmutableFloat2DoubleMultimap(new Float2DoubleListMultimap());

    private final Float2DoubleMultimap delegate;

    private ImmutableFloat2DoubleMultimap(Float2DoubleMultimap delegate) {
        this.delegate = delegate;
    }

    public static Float2DoubleMultimap of() {
        return EMPTY;
    }

    public static Float2DoubleMultimap copyOf(Float2DoubleMultimap source) {
        if (source instanceof ImmutableFloat2DoubleMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Float2DoubleMultimap copy = source.hasDistinctValues()
                ? new Float2DoubleSetMultimap()
                : new Float2DoubleListMultimap();
        source.forEach(copy::put);
        return new ImmutableFloat2DoubleMultimap(copy);
    }

    public static Float2DoubleMultimap wrap(Float2DoubleMultimap target) {
        if (target instanceof ImmutableFloat2DoubleMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableFloat2DoubleMultimap(target);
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
    public boolean containsKey(float key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(float key, double value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(float key) {
        return delegate.count(key);
    }

    @Override
    public DoubleCollection get(float key) {
        return ImmutableDoubleCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(float key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatDoublePredicate filter) {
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
