/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.LongByteConsumer;
import com.cleanroommc.vectra.api.function.LongBytePredicate;
import com.cleanroommc.vectra.api.multimap.longs.Long2ByteMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteCollection;
import com.cleanroommc.vectra.multimap.longs.Long2ByteListMultimap;
import com.cleanroommc.vectra.multimap.longs.Long2ByteSetMultimap;

import java.util.stream.LongStream;

public final class ImmutableLong2ByteMultimap implements Long2ByteMultimap, Immutable {

    private static final Long2ByteMultimap EMPTY = new ImmutableLong2ByteMultimap(new Long2ByteListMultimap());

    private final Long2ByteMultimap delegate;

    private ImmutableLong2ByteMultimap(Long2ByteMultimap delegate) {
        this.delegate = delegate;
    }

    public static Long2ByteMultimap of() {
        return EMPTY;
    }

    public static Long2ByteMultimap copyOf(Long2ByteMultimap source) {
        if (source instanceof ImmutableLong2ByteMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Long2ByteMultimap copy = source.hasDistinctValues() ? new Long2ByteSetMultimap() : new Long2ByteListMultimap();
        source.forEach(copy::put);
        return new ImmutableLong2ByteMultimap(copy);
    }

    public static Long2ByteMultimap wrap(Long2ByteMultimap target) {
        if (target instanceof ImmutableLong2ByteMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableLong2ByteMultimap(target);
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
    public boolean containsEntry(long key, byte value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(long key) {
        return delegate.count(key);
    }

    @Override
    public ByteCollection get(long key) {
        return ImmutableByteCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(long key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(long key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongBytePredicate filter) {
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
