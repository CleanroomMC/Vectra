/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.LongDoubleConsumer;
import com.cleanroommc.vectra.api.function.LongDoublePredicate;
import com.cleanroommc.vectra.api.multimap.longs.Long2DoubleMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleCollection;
import com.cleanroommc.vectra.multimap.longs.Long2DoubleListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2DoubleSetMultimap;

import java.util.stream.LongStream;

public final class ImmutableLong2DoubleMultimap implements Long2DoubleMultimap, Immutable {

    private static final Long2DoubleMultimap EMPTY = new ImmutableLong2DoubleMultimap(new Long2DoubleListMultimap());

    private final Long2DoubleMultimap delegate;

    private ImmutableLong2DoubleMultimap(Long2DoubleMultimap delegate) {
        this.delegate = delegate;
    }

    public static Long2DoubleMultimap of() {
        return EMPTY;
    }

    public static Long2DoubleMultimap copyOf(Long2DoubleMultimap source) {
        if (source instanceof ImmutableLong2DoubleMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Long2DoubleMultimap copy = source.hasDistinctValues()
                ? new Long2DoubleSetMultimap()
                : new Long2DoubleListMultimap();
        source.forEach(copy::put);
        return new ImmutableLong2DoubleMultimap(copy);
    }

    public static Long2DoubleMultimap wrap(Long2DoubleMultimap target) {
        if (target instanceof ImmutableLong2DoubleMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableLong2DoubleMultimap(target);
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
    public boolean containsEntry(long key, double value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(long key) {
        return delegate.count(key);
    }

    @Override
    public DoubleCollection get(long key) {
        return ImmutableDoubleCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(long key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongDoublePredicate filter) {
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
