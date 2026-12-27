/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.FloatFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatPredicate;
import com.cleanroommc.vectra.api.multimap.floats.Float2FloatMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.multimap.floats.Float2FloatListMultimap;
import com.cleanroommc.vectra.multimap.floats.Float2FloatSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableFloat2FloatMultimap implements Float2FloatMultimap, Immutable {

    private static final Float2FloatMultimap EMPTY = new ImmutableFloat2FloatMultimap(new Float2FloatListMultimap());

    private final Float2FloatMultimap delegate;

    private ImmutableFloat2FloatMultimap(Float2FloatMultimap delegate) {
        this.delegate = delegate;
    }

    public static Float2FloatMultimap of() {
        return EMPTY;
    }

    public static Float2FloatMultimap copyOf(Float2FloatMultimap source) {
        if (source instanceof ImmutableFloat2FloatMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Float2FloatMultimap copy = source.hasDistinctValues()
                ? new Float2FloatSetMultimap()
                : new Float2FloatListMultimap();
        source.forEach(copy::put);
        return new ImmutableFloat2FloatMultimap(copy);
    }

    public static Float2FloatMultimap wrap(Float2FloatMultimap target) {
        if (target instanceof ImmutableFloat2FloatMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableFloat2FloatMultimap(target);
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
    public boolean containsEntry(float key, float value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(float key) {
        return delegate.count(key);
    }

    @Override
    public FloatCollection get(float key) {
        return ImmutableFloatCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(float key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatFloatPredicate filter) {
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
