/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.FloatIntConsumer;
import com.cleanroommc.vectra.api.function.FloatIntPredicate;
import com.cleanroommc.vectra.api.multimap.floats.Float2IntMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntCollection;
import com.cleanroommc.vectra.multimap.floats.Float2IntListMultimap;
import com.cleanroommc.vectra.multimap.floats.Float2IntSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableFloat2IntMultimap implements Float2IntMultimap, Immutable {

    private static final Float2IntMultimap EMPTY = new ImmutableFloat2IntMultimap(new Float2IntListMultimap());

    private final Float2IntMultimap delegate;

    private ImmutableFloat2IntMultimap(Float2IntMultimap delegate) {
        this.delegate = delegate;
    }

    public static Float2IntMultimap of() {
        return EMPTY;
    }

    public static Float2IntMultimap copyOf(Float2IntMultimap source) {
        if (source instanceof ImmutableFloat2IntMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Float2IntMultimap copy = source.hasDistinctValues() ? new Float2IntSetMultimap() : new Float2IntListMultimap();
        source.forEach(copy::put);
        return new ImmutableFloat2IntMultimap(copy);
    }

    public static Float2IntMultimap wrap(Float2IntMultimap target) {
        if (target instanceof ImmutableFloat2IntMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableFloat2IntMultimap(target);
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
    public boolean containsEntry(float key, int value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(float key) {
        return delegate.count(key);
    }

    @Override
    public IntCollection get(float key) {
        return ImmutableIntCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(float key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatIntPredicate filter) {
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
