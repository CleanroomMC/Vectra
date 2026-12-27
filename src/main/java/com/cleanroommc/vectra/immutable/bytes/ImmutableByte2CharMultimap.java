/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.ByteCharConsumer;
import com.cleanroommc.vectra.api.function.ByteCharPredicate;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2CharMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharCollection;
import com.cleanroommc.vectra.multimap.bytes.Byte2CharListMultimap;
import com.cleanroommc.vectra.multimap.bytes.Byte2CharSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableByte2CharMultimap implements Byte2CharMultimap, Immutable {

    private static final Byte2CharMultimap EMPTY = new ImmutableByte2CharMultimap(new Byte2CharListMultimap());

    private final Byte2CharMultimap delegate;

    private ImmutableByte2CharMultimap(Byte2CharMultimap delegate) {
        this.delegate = delegate;
    }

    public static Byte2CharMultimap of() {
        return EMPTY;
    }

    public static Byte2CharMultimap copyOf(Byte2CharMultimap source) {
        if (source instanceof ImmutableByte2CharMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Byte2CharMultimap copy = source.hasDistinctValues() ? new Byte2CharSetMultimap() : new Byte2CharListMultimap();
        source.forEach(copy::put);
        return new ImmutableByte2CharMultimap(copy);
    }

    public static Byte2CharMultimap wrap(Byte2CharMultimap target) {
        if (target instanceof ImmutableByte2CharMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableByte2CharMultimap(target);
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
    public boolean containsEntry(byte key, char value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(byte key) {
        return delegate.count(key);
    }

    @Override
    public CharCollection get(byte key) {
        return ImmutableCharCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(byte key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteCharPredicate filter) {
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
