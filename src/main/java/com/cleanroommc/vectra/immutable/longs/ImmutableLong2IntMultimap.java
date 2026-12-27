/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.LongIntConsumer;
import com.cleanroommc.vectra.api.function.LongIntPredicate;
import com.cleanroommc.vectra.api.multimap.longs.Long2IntMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntCollection;
import com.cleanroommc.vectra.multimap.longs.Long2IntListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2IntSetMultimap;

import java.util.stream.LongStream;

public final class ImmutableLong2IntMultimap implements Long2IntMultimap, Immutable {

    private static final Long2IntMultimap EMPTY = new ImmutableLong2IntMultimap(new Long2IntListMultimap());

    private final Long2IntMultimap delegate;

    private ImmutableLong2IntMultimap(Long2IntMultimap delegate) {
        this.delegate = delegate;
    }

    public static Long2IntMultimap of() {
        return EMPTY;
    }

    public static Long2IntMultimap copyOf(Long2IntMultimap source) {
        if (source instanceof ImmutableLong2IntMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Long2IntMultimap copy = source.hasDistinctValues() ? new Long2IntSetMultimap() : new Long2IntListMultimap();
        source.forEach(copy::put);
        return new ImmutableLong2IntMultimap(copy);
    }

    public static Long2IntMultimap wrap(Long2IntMultimap target) {
        if (target instanceof ImmutableLong2IntMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableLong2IntMultimap(target);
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
    public boolean containsEntry(long key, int value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(long key) {
        return delegate.count(key);
    }

    @Override
    public IntCollection get(long key) {
        return ImmutableIntCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(long key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongIntPredicate filter) {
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
