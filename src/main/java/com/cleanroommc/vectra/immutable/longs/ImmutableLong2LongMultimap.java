/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.LongLongConsumer;
import com.cleanroommc.vectra.api.function.LongLongPredicate;
import com.cleanroommc.vectra.api.multimap.longs.Long2LongMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.multimap.longs.Long2LongListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2LongSetMultimap;

import java.util.stream.LongStream;

public final class ImmutableLong2LongMultimap implements Long2LongMultimap, Immutable {

    private static final Long2LongMultimap EMPTY = new ImmutableLong2LongMultimap(new Long2LongListMultimap());

    private final Long2LongMultimap delegate;

    private ImmutableLong2LongMultimap(Long2LongMultimap delegate) {
        this.delegate = delegate;
    }

    public static Long2LongMultimap of() {
        return EMPTY;
    }

    public static Long2LongMultimap copyOf(Long2LongMultimap source) {
        if (source instanceof ImmutableLong2LongMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Long2LongMultimap copy = source.hasDistinctValues() ? new Long2LongSetMultimap() : new Long2LongListMultimap();
        source.forEach(copy::put);
        return new ImmutableLong2LongMultimap(copy);
    }

    public static Long2LongMultimap wrap(Long2LongMultimap target) {
        if (target instanceof ImmutableLong2LongMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableLong2LongMultimap(target);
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
    public boolean containsEntry(long key, long value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(long key) {
        return delegate.count(key);
    }

    @Override
    public LongCollection get(long key) {
        return ImmutableLongCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(long key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongLongPredicate filter) {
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
