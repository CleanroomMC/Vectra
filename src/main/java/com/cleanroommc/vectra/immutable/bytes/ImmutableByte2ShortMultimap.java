/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.ByteShortConsumer;
import com.cleanroommc.vectra.api.function.ByteShortPredicate;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2ShortMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShortCollection;
import com.cleanroommc.vectra.multimap.bytes.Byte2ShortListMultimap;
import com.cleanroommc.vectra.multimap.bytes.Byte2ShortSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableByte2ShortMultimap implements Byte2ShortMultimap, Immutable {

    private static final Byte2ShortMultimap EMPTY = new ImmutableByte2ShortMultimap(new Byte2ShortListMultimap());

    private final Byte2ShortMultimap delegate;

    private ImmutableByte2ShortMultimap(Byte2ShortMultimap delegate) {
        this.delegate = delegate;
    }

    public static Byte2ShortMultimap of() {
        return EMPTY;
    }

    public static Byte2ShortMultimap copyOf(Byte2ShortMultimap source) {
        if (source instanceof ImmutableByte2ShortMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        Byte2ShortMultimap copy = source instanceof Byte2ShortSetMultimap
                ? new Byte2ShortSetMultimap()
                : new Byte2ShortListMultimap();
        source.forEach(copy::put);
        return new ImmutableByte2ShortMultimap(copy);
    }

    public static Byte2ShortMultimap wrap(Byte2ShortMultimap target) {
        if (target instanceof ImmutableByte2ShortMultimap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByte2ShortMultimap(target);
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
    public boolean containsEntry(byte key, short value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(byte key) {
        return delegate.count(key);
    }

    @Override
    public ShortCollection get(byte key) {
        return ImmutableShortCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(byte key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteShortPredicate filter) {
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
