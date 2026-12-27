/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.FloatCharConsumer;
import com.cleanroommc.vectra.api.function.FloatCharPredicate;
import com.cleanroommc.vectra.api.multimap.floats.Float2CharMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharCollection;
import com.cleanroommc.vectra.multimap.floats.Float2CharListMultimap;
import com.cleanroommc.vectra.multimap.floats.Float2CharSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableFloat2CharMultimap implements Float2CharMultimap, Immutable {

    private static final Float2CharMultimap EMPTY = new ImmutableFloat2CharMultimap(new Float2CharListMultimap());

    private final Float2CharMultimap delegate;

    private ImmutableFloat2CharMultimap(Float2CharMultimap delegate) {
        this.delegate = delegate;
    }

    public static Float2CharMultimap of() {
        return EMPTY;
    }

    public static Float2CharMultimap copyOf(Float2CharMultimap source) {
        if (source instanceof ImmutableFloat2CharMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Float2CharMultimap copy = source.hasDistinctValues()
                ? new Float2CharSetMultimap()
                : new Float2CharListMultimap();
        source.forEach(copy::put);
        return new ImmutableFloat2CharMultimap(copy);
    }

    public static Float2CharMultimap wrap(Float2CharMultimap target) {
        if (target instanceof ImmutableFloat2CharMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableFloat2CharMultimap(target);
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
    public boolean containsEntry(float key, char value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(float key) {
        return delegate.count(key);
    }

    @Override
    public CharCollection get(float key) {
        return ImmutableCharCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(float key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatCharPredicate filter) {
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
