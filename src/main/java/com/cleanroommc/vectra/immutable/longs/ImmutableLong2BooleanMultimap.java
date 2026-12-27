/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.LongBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongBooleanPredicate;
import com.cleanroommc.vectra.api.multimap.longs.Long2BooleanMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanCollection;
import com.cleanroommc.vectra.multimap.longs.Long2BooleanListMultimap;

import java.util.stream.LongStream;

public final class ImmutableLong2BooleanMultimap implements Long2BooleanMultimap, Immutable {

    private static final Long2BooleanMultimap EMPTY = new ImmutableLong2BooleanMultimap(new Long2BooleanListMultimap());

    private final Long2BooleanMultimap delegate;

    private ImmutableLong2BooleanMultimap(Long2BooleanMultimap delegate) {
        this.delegate = delegate;
    }

    public static Long2BooleanMultimap of() {
        return EMPTY;
    }

    public static Long2BooleanMultimap copyOf(Long2BooleanMultimap source) {
        if (source instanceof ImmutableLong2BooleanMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        Long2BooleanMultimap copy = new Long2BooleanListMultimap();
        source.forEach(copy::put);
        return new ImmutableLong2BooleanMultimap(copy);
    }

    public static Long2BooleanMultimap wrap(Long2BooleanMultimap target) {
        if (target instanceof ImmutableLong2BooleanMultimap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLong2BooleanMultimap(target);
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
    public boolean containsEntry(long key, boolean value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(long key) {
        return delegate.count(key);
    }

    @Override
    public BooleanCollection get(long key) {
        return ImmutableBooleanCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(long key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongBooleanPredicate filter) {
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
