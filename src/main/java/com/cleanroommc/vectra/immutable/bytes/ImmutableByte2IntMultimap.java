/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.ByteIntConsumer;
import com.cleanroommc.vectra.api.function.ByteIntPredicate;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2IntMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntCollection;
import com.cleanroommc.vectra.multimap.bytes.Byte2IntListMultimap;
import com.cleanroommc.vectra.multimap.bytes.Byte2IntSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableByte2IntMultimap implements Byte2IntMultimap, Immutable {

    private static final Byte2IntMultimap EMPTY = new ImmutableByte2IntMultimap(new Byte2IntListMultimap());

    private final Byte2IntMultimap delegate;

    private ImmutableByte2IntMultimap(Byte2IntMultimap delegate) {
        this.delegate = delegate;
    }

    public static Byte2IntMultimap of() {
        return EMPTY;
    }

    public static Byte2IntMultimap copyOf(Byte2IntMultimap source) {
        if (source instanceof ImmutableByte2IntMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Byte2IntMultimap copy = source.hasDistinctValues() ? new Byte2IntSetMultimap() : new Byte2IntListMultimap();
        source.forEach(copy::put);
        return new ImmutableByte2IntMultimap(copy);
    }

    public static Byte2IntMultimap wrap(Byte2IntMultimap target) {
        if (target instanceof ImmutableByte2IntMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableByte2IntMultimap(target);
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
    public boolean containsEntry(byte key, int value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(byte key) {
        return delegate.count(key);
    }

    @Override
    public IntCollection get(byte key) {
        return ImmutableIntCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(byte key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteIntPredicate filter) {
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
