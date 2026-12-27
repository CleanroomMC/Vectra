/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.FloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatBooleanPredicate;
import com.cleanroommc.vectra.api.multimap.floats.Float2BooleanMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanCollection;
import com.cleanroommc.vectra.multimap.floats.Float2BooleanListMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableFloat2BooleanMultimap implements Float2BooleanMultimap, Immutable {

    private static final Float2BooleanMultimap EMPTY = new ImmutableFloat2BooleanMultimap(new Float2BooleanListMultimap());

    private final Float2BooleanMultimap delegate;

    private ImmutableFloat2BooleanMultimap(Float2BooleanMultimap delegate) {
        this.delegate = delegate;
    }

    public static Float2BooleanMultimap of() {
        return EMPTY;
    }

    public static Float2BooleanMultimap copyOf(Float2BooleanMultimap source) {
        if (source instanceof ImmutableFloat2BooleanMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        Float2BooleanMultimap copy = new Float2BooleanListMultimap();
        source.forEach(copy::put);
        return new ImmutableFloat2BooleanMultimap(copy);
    }

    public static Float2BooleanMultimap wrap(Float2BooleanMultimap target) {
        if (target instanceof ImmutableFloat2BooleanMultimap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloat2BooleanMultimap(target);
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
    public boolean containsEntry(float key, boolean value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(float key) {
        return delegate.count(key);
    }

    @Override
    public BooleanCollection get(float key) {
        return ImmutableBooleanCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(float key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatBooleanPredicate filter) {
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
