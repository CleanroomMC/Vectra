/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.FloatShortConsumer;
import com.cleanroommc.vectra.api.function.FloatShortPredicate;
import com.cleanroommc.vectra.api.multimap.floats.Float2ShortMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShortCollection;
import com.cleanroommc.vectra.multimap.floats.Float2ShortListMultimap;
import com.cleanroommc.vectra.multimap.floats.Float2ShortSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableFloat2ShortMultimap implements Float2ShortMultimap, Immutable {

    private static final Float2ShortMultimap EMPTY = new ImmutableFloat2ShortMultimap(new Float2ShortListMultimap());

    private final Float2ShortMultimap delegate;

    private ImmutableFloat2ShortMultimap(Float2ShortMultimap delegate) {
        this.delegate = delegate;
    }

    public static Float2ShortMultimap of() {
        return EMPTY;
    }

    public static Float2ShortMultimap copyOf(Float2ShortMultimap source) {
        if (source instanceof ImmutableFloat2ShortMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Float2ShortMultimap copy = source.hasDistinctValues()
                ? new Float2ShortSetMultimap()
                : new Float2ShortListMultimap();
        source.forEach(copy::put);
        return new ImmutableFloat2ShortMultimap(copy);
    }

    public static Float2ShortMultimap wrap(Float2ShortMultimap target) {
        if (target instanceof ImmutableFloat2ShortMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableFloat2ShortMultimap(target);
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
    public boolean containsEntry(float key, short value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(float key) {
        return delegate.count(key);
    }

    @Override
    public ShortCollection get(float key) {
        return ImmutableShortCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(float key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatShortPredicate filter) {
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
