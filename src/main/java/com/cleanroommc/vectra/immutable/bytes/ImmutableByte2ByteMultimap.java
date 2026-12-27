/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.ByteByteConsumer;
import com.cleanroommc.vectra.api.function.ByteBytePredicate;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2ByteMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.multimap.bytes.Byte2ByteListMultimap;
import com.cleanroommc.vectra.multimap.bytes.Byte2ByteSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableByte2ByteMultimap implements Byte2ByteMultimap, Immutable {

    private static final Byte2ByteMultimap EMPTY = new ImmutableByte2ByteMultimap(new Byte2ByteListMultimap());

    private final Byte2ByteMultimap delegate;

    private ImmutableByte2ByteMultimap(Byte2ByteMultimap delegate) {
        this.delegate = delegate;
    }

    public static Byte2ByteMultimap of() {
        return EMPTY;
    }

    public static Byte2ByteMultimap copyOf(Byte2ByteMultimap source) {
        if (source instanceof ImmutableByte2ByteMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Byte2ByteMultimap copy = source.hasDistinctValues() ? new Byte2ByteSetMultimap() : new Byte2ByteListMultimap();
        source.forEach(copy::put);
        return new ImmutableByte2ByteMultimap(copy);
    }

    public static Byte2ByteMultimap wrap(Byte2ByteMultimap target) {
        if (target instanceof ImmutableByte2ByteMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableByte2ByteMultimap(target);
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
    public boolean containsKey(byte key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(byte key, byte value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(byte key) {
        return delegate.count(key);
    }

    @Override
    public ByteCollection get(byte key) {
        return ImmutableByteCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(byte key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteBytePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream keyStream() {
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
