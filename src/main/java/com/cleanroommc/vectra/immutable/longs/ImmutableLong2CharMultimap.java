/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.LongCharConsumer;
import com.cleanroommc.vectra.api.function.LongCharPredicate;
import com.cleanroommc.vectra.api.multimap.longs.Long2CharMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharCollection;
import com.cleanroommc.vectra.multimap.longs.Long2CharListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2CharSetMultimap;

import java.util.stream.LongStream;

public final class ImmutableLong2CharMultimap implements Long2CharMultimap, Immutable {

    private static final Long2CharMultimap EMPTY = new ImmutableLong2CharMultimap(new Long2CharListMultimap());

    private final Long2CharMultimap delegate;

    private ImmutableLong2CharMultimap(Long2CharMultimap delegate) {
        this.delegate = delegate;
    }

    public static Long2CharMultimap of() {
        return EMPTY;
    }

    public static Long2CharMultimap copyOf(Long2CharMultimap source) {
        if (source instanceof ImmutableLong2CharMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Long2CharMultimap copy = source.hasDistinctValues() ? new Long2CharSetMultimap() : new Long2CharListMultimap();
        source.forEach(copy::put);
        return new ImmutableLong2CharMultimap(copy);
    }

    public static Long2CharMultimap wrap(Long2CharMultimap target) {
        if (target instanceof ImmutableLong2CharMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableLong2CharMultimap(target);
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
    public boolean containsEntry(long key, char value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(long key) {
        return delegate.count(key);
    }

    @Override
    public CharCollection get(long key) {
        return ImmutableCharCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(long key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongCharPredicate filter) {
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
