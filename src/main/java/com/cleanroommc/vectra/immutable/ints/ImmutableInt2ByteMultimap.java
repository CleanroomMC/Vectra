/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.IntByteConsumer;
import com.cleanroommc.vectra.api.function.IntBytePredicate;
import com.cleanroommc.vectra.api.multimap.ints.Int2ByteMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteCollection;
import com.cleanroommc.vectra.multimap.ints.Int2ByteListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2ByteSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableInt2ByteMultimap implements Int2ByteMultimap, Immutable {

    private static final Int2ByteMultimap EMPTY = new ImmutableInt2ByteMultimap(new Int2ByteListMultimap());

    private final Int2ByteMultimap delegate;

    private ImmutableInt2ByteMultimap(Int2ByteMultimap delegate) {
        this.delegate = delegate;
    }

    public static Int2ByteMultimap of() {
        return EMPTY;
    }

    public static Int2ByteMultimap copyOf(Int2ByteMultimap source) {
        if (source instanceof ImmutableInt2ByteMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Int2ByteMultimap copy = source.hasDistinctValues() ? new Int2ByteSetMultimap() : new Int2ByteListMultimap();
        source.forEach(copy::put);
        return new ImmutableInt2ByteMultimap(copy);
    }

    public static Int2ByteMultimap wrap(Int2ByteMultimap target) {
        if (target instanceof ImmutableInt2ByteMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableInt2ByteMultimap(target);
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
    public boolean containsKey(int key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(int key, byte value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(int key) {
        return delegate.count(key);
    }

    @Override
    public ByteCollection get(int key) {
        return ImmutableByteCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(int key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntBytePredicate filter) {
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
