/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.ByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteDoublePredicate;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2DoubleMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleCollection;
import com.cleanroommc.vectra.multimap.bytes.Byte2DoubleListMultimap;
import com.cleanroommc.vectra.multimap.bytes.Byte2DoubleSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableByte2DoubleMultimap implements Byte2DoubleMultimap, Immutable {

    private static final Byte2DoubleMultimap EMPTY = new ImmutableByte2DoubleMultimap(new Byte2DoubleListMultimap());

    private final Byte2DoubleMultimap delegate;

    private ImmutableByte2DoubleMultimap(Byte2DoubleMultimap delegate) {
        this.delegate = delegate;
    }

    public static Byte2DoubleMultimap of() {
        return EMPTY;
    }

    public static Byte2DoubleMultimap copyOf(Byte2DoubleMultimap source) {
        if (source instanceof ImmutableByte2DoubleMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Byte2DoubleMultimap copy = source.hasDistinctValues()
                ? new Byte2DoubleSetMultimap()
                : new Byte2DoubleListMultimap();
        source.forEach(copy::put);
        return new ImmutableByte2DoubleMultimap(copy);
    }

    public static Byte2DoubleMultimap wrap(Byte2DoubleMultimap target) {
        if (target instanceof ImmutableByte2DoubleMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableByte2DoubleMultimap(target);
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
    public boolean containsEntry(byte key, double value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(byte key) {
        return delegate.count(key);
    }

    @Override
    public DoubleCollection get(byte key) {
        return ImmutableDoubleCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(byte key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteDoublePredicate filter) {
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
