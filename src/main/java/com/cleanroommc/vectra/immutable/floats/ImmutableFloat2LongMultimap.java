/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.FloatLongConsumer;
import com.cleanroommc.vectra.api.function.FloatLongPredicate;
import com.cleanroommc.vectra.api.multimap.floats.Float2LongMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongCollection;
import com.cleanroommc.vectra.multimap.floats.Float2LongListMultimap;
import com.cleanroommc.vectra.multimap.floats.Float2LongSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableFloat2LongMultimap implements Float2LongMultimap, Immutable {

    private static final Float2LongMultimap EMPTY = new ImmutableFloat2LongMultimap(new Float2LongListMultimap());

    private final Float2LongMultimap delegate;

    private ImmutableFloat2LongMultimap(Float2LongMultimap delegate) {
        this.delegate = delegate;
    }

    public static Float2LongMultimap of() {
        return EMPTY;
    }

    public static Float2LongMultimap copyOf(Float2LongMultimap source) {
        if (source instanceof ImmutableFloat2LongMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Float2LongMultimap copy = source.hasDistinctValues()
                ? new Float2LongSetMultimap()
                : new Float2LongListMultimap();
        source.forEach(copy::put);
        return new ImmutableFloat2LongMultimap(copy);
    }

    public static Float2LongMultimap wrap(Float2LongMultimap target) {
        if (target instanceof ImmutableFloat2LongMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableFloat2LongMultimap(target);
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
    public boolean containsEntry(float key, long value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(float key) {
        return delegate.count(key);
    }

    @Override
    public LongCollection get(float key) {
        return ImmutableLongCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(float key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatLongPredicate filter) {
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
