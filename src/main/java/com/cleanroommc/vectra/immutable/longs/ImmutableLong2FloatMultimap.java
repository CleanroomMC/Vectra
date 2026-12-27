/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.LongFloatConsumer;
import com.cleanroommc.vectra.api.function.LongFloatPredicate;
import com.cleanroommc.vectra.api.multimap.longs.Long2FloatMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatCollection;
import com.cleanroommc.vectra.multimap.longs.Long2FloatListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2FloatSetMultimap;

import java.util.stream.LongStream;

public final class ImmutableLong2FloatMultimap implements Long2FloatMultimap, Immutable {

    private static final Long2FloatMultimap EMPTY = new ImmutableLong2FloatMultimap(new Long2FloatListMultimap());

    private final Long2FloatMultimap delegate;

    private ImmutableLong2FloatMultimap(Long2FloatMultimap delegate) {
        this.delegate = delegate;
    }

    public static Long2FloatMultimap of() {
        return EMPTY;
    }

    public static Long2FloatMultimap copyOf(Long2FloatMultimap source) {
        if (source instanceof ImmutableLong2FloatMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Long2FloatMultimap copy = source.hasDistinctValues()
                ? new Long2FloatSetMultimap()
                : new Long2FloatListMultimap();
        source.forEach(copy::put);
        return new ImmutableLong2FloatMultimap(copy);
    }

    public static Long2FloatMultimap wrap(Long2FloatMultimap target) {
        if (target instanceof ImmutableLong2FloatMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableLong2FloatMultimap(target);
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
    public boolean containsKey(long key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(long key, float value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(long key) {
        return delegate.count(key);
    }

    @Override
    public FloatCollection get(long key) {
        return ImmutableFloatCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(long key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongFloatPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongStream keyStream() {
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
