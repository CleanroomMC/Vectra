/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.ByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteBooleanPredicate;
import com.cleanroommc.vectra.api.multimap.bytes.Byte2BooleanMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanCollection;
import com.cleanroommc.vectra.multimap.bytes.Byte2BooleanListMultimap;

import java.util.stream.IntStream;

public final class ImmutableByte2BooleanMultimap implements Byte2BooleanMultimap, Immutable {

    private static final Byte2BooleanMultimap EMPTY = new ImmutableByte2BooleanMultimap(new Byte2BooleanListMultimap());

    private final Byte2BooleanMultimap delegate;

    private ImmutableByte2BooleanMultimap(Byte2BooleanMultimap delegate) {
        this.delegate = delegate;
    }

    public static Byte2BooleanMultimap of() {
        return EMPTY;
    }

    public static Byte2BooleanMultimap copyOf(Byte2BooleanMultimap source) {
        if (source instanceof ImmutableByte2BooleanMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        Byte2BooleanMultimap copy = new Byte2BooleanListMultimap();
        source.forEach(copy::put);
        return new ImmutableByte2BooleanMultimap(copy);
    }

    public static Byte2BooleanMultimap wrap(Byte2BooleanMultimap target) {
        if (target instanceof ImmutableByte2BooleanMultimap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByte2BooleanMultimap(target);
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
    public boolean containsEntry(byte key, boolean value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(byte key) {
        return delegate.count(key);
    }

    @Override
    public BooleanCollection get(byte key) {
        return ImmutableBooleanCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(byte key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(byte key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ByteBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ByteBooleanPredicate filter) {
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
