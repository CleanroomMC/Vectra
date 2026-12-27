/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.ByteLongConsumer;
import com.cleanroommc.vectra.api.function.ByteLongPredicate;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2LongMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongCollection;
import com.cleanroommc.vectra.multimap.bytes.Byte2LongListMultimap;
import com.cleanroommc.vectra.multimap.bytes.Byte2LongSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableByte2LongMultimap implements Byte2LongMultimap, Immutable {

    private static final Byte2LongMultimap EMPTY = new ImmutableByte2LongMultimap(new Byte2LongListMultimap());

    private final Byte2LongMultimap delegate;

    private ImmutableByte2LongMultimap(Byte2LongMultimap delegate) {
        this.delegate = delegate;
    }

    public static Byte2LongMultimap of() {
        return EMPTY;
    }

    public static Byte2LongMultimap copyOf(Byte2LongMultimap source) {
        if (source instanceof ImmutableByte2LongMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Byte2LongMultimap copy = source.hasDistinctValues() ? new Byte2LongSetMultimap() : new Byte2LongListMultimap();
        source.forEach(copy::put);
        return new ImmutableByte2LongMultimap(copy);
    }

    public static Byte2LongMultimap wrap(Byte2LongMultimap target) {
        if (target instanceof ImmutableByte2LongMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableByte2LongMultimap(target);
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
    public boolean containsEntry(byte key, long value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(byte key) {
        return delegate.count(key);
    }

    @Override
    public LongCollection get(byte key) {
        return ImmutableLongCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(byte key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteLongPredicate filter) {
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
