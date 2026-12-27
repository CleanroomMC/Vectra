/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.ShortByteConsumer;
import com.cleanroommc.vectra.api.function.ShortBytePredicate;
import com.cleanroommc.vectra.api.multimap.shorts.Short2ByteMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteCollection;
import com.cleanroommc.vectra.multimap.shorts.Short2ByteListMultimap;
import com.cleanroommc.vectra.multimap.shorts.Short2ByteSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableShort2ByteMultimap implements Short2ByteMultimap, Immutable {

    private static final Short2ByteMultimap EMPTY = new ImmutableShort2ByteMultimap(new Short2ByteListMultimap());

    private final Short2ByteMultimap delegate;

    private ImmutableShort2ByteMultimap(Short2ByteMultimap delegate) {
        this.delegate = delegate;
    }

    public static Short2ByteMultimap of() {
        return EMPTY;
    }

    public static Short2ByteMultimap copyOf(Short2ByteMultimap source) {
        if (source instanceof ImmutableShort2ByteMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Short2ByteMultimap copy = source.hasDistinctValues()
                ? new Short2ByteSetMultimap()
                : new Short2ByteListMultimap();
        source.forEach(copy::put);
        return new ImmutableShort2ByteMultimap(copy);
    }

    public static Short2ByteMultimap wrap(Short2ByteMultimap target) {
        if (target instanceof ImmutableShort2ByteMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableShort2ByteMultimap(target);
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
    public boolean containsKey(short key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(short key, byte value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(short key) {
        return delegate.count(key);
    }

    @Override
    public ByteCollection get(short key) {
        return ImmutableByteCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(short key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortBytePredicate filter) {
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
