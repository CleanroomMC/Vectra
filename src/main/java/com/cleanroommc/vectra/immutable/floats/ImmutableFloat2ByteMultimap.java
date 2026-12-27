/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.FloatByteConsumer;
import com.cleanroommc.vectra.api.function.FloatBytePredicate;
import com.cleanroommc.vectra.api.multimap.floats.Float2ByteMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteCollection;
import com.cleanroommc.vectra.multimap.floats.Float2ByteListMultimap;
import com.cleanroommc.vectra.multimap.floats.Float2ByteSetMultimap;

import java.util.stream.DoubleStream;

public final class ImmutableFloat2ByteMultimap implements Float2ByteMultimap, Immutable {

    private static final Float2ByteMultimap EMPTY = new ImmutableFloat2ByteMultimap(new Float2ByteListMultimap());

    private final Float2ByteMultimap delegate;

    private ImmutableFloat2ByteMultimap(Float2ByteMultimap delegate) {
        this.delegate = delegate;
    }

    public static Float2ByteMultimap of() {
        return EMPTY;
    }

    public static Float2ByteMultimap copyOf(Float2ByteMultimap source) {
        if (source instanceof ImmutableFloat2ByteMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Float2ByteMultimap copy = source.hasDistinctValues()
                ? new Float2ByteSetMultimap()
                : new Float2ByteListMultimap();
        source.forEach(copy::put);
        return new ImmutableFloat2ByteMultimap(copy);
    }

    public static Float2ByteMultimap wrap(Float2ByteMultimap target) {
        if (target instanceof ImmutableFloat2ByteMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableFloat2ByteMultimap(target);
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
    public boolean containsEntry(float key, byte value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(float key) {
        return delegate.count(key);
    }

    @Override
    public ByteCollection get(float key) {
        return ImmutableByteCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(float key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(float key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(FloatBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(FloatBytePredicate filter) {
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
