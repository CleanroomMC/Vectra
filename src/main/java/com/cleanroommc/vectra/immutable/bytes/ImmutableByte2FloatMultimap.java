/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.ByteFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatPredicate;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2FloatMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatCollection;
import com.cleanroommc.vectra.multimap.bytes.Byte2FloatListMultimap;
import com.cleanroommc.vectra.multimap.bytes.Byte2FloatSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableByte2FloatMultimap implements Byte2FloatMultimap, Immutable {

    private static final Byte2FloatMultimap EMPTY = new ImmutableByte2FloatMultimap(new Byte2FloatListMultimap());

    private final Byte2FloatMultimap delegate;

    private ImmutableByte2FloatMultimap(Byte2FloatMultimap delegate) {
        this.delegate = delegate;
    }

    public static Byte2FloatMultimap of() {
        return EMPTY;
    }

    public static Byte2FloatMultimap copyOf(Byte2FloatMultimap source) {
        if (source instanceof ImmutableByte2FloatMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Byte2FloatMultimap copy = source.hasDistinctValues()
                ? new Byte2FloatSetMultimap()
                : new Byte2FloatListMultimap();
        source.forEach(copy::put);
        return new ImmutableByte2FloatMultimap(copy);
    }

    public static Byte2FloatMultimap wrap(Byte2FloatMultimap target) {
        if (target instanceof ImmutableByte2FloatMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableByte2FloatMultimap(target);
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
    public boolean containsEntry(byte key, float value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(byte key) {
        return delegate.count(key);
    }

    @Override
    public FloatCollection get(byte key) {
        return ImmutableFloatCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(byte key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteFloatPredicate filter) {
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
