/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.LongShortConsumer;
import com.cleanroommc.vectra.api.function.LongShortPredicate;
import com.cleanroommc.vectra.api.multimap.longs.Long2ShortMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShortCollection;
import com.cleanroommc.vectra.multimap.longs.Long2ShortListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2ShortSetMultimap;

import java.util.stream.LongStream;

public final class ImmutableLong2ShortMultimap implements Long2ShortMultimap, Immutable {

    private static final Long2ShortMultimap EMPTY = new ImmutableLong2ShortMultimap(new Long2ShortListMultimap());

    private final Long2ShortMultimap delegate;

    private ImmutableLong2ShortMultimap(Long2ShortMultimap delegate) {
        this.delegate = delegate;
    }

    public static Long2ShortMultimap of() {
        return EMPTY;
    }

    public static Long2ShortMultimap copyOf(Long2ShortMultimap source) {
        if (source instanceof ImmutableLong2ShortMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Long2ShortMultimap copy = source.hasDistinctValues()
                ? new Long2ShortSetMultimap()
                : new Long2ShortListMultimap();
        source.forEach(copy::put);
        return new ImmutableLong2ShortMultimap(copy);
    }

    public static Long2ShortMultimap wrap(Long2ShortMultimap target) {
        if (target instanceof ImmutableLong2ShortMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableLong2ShortMultimap(target);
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
    public boolean containsEntry(long key, short value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(long key) {
        return delegate.count(key);
    }

    @Override
    public ShortCollection get(long key) {
        return ImmutableShortCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(long key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongShortPredicate filter) {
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
