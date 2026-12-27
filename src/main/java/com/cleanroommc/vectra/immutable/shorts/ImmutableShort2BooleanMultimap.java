/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.ShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortBooleanPredicate;
import com.cleanroommc.vectra.api.multimap.shorts.Short2BooleanMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanCollection;
import com.cleanroommc.vectra.multimap.shorts.Short2BooleanListMultimap;

import java.util.stream.IntStream;

public final class ImmutableShort2BooleanMultimap implements Short2BooleanMultimap, Immutable {

    private static final Short2BooleanMultimap EMPTY = new ImmutableShort2BooleanMultimap(new Short2BooleanListMultimap());

    private final Short2BooleanMultimap delegate;

    private ImmutableShort2BooleanMultimap(Short2BooleanMultimap delegate) {
        this.delegate = delegate;
    }

    public static Short2BooleanMultimap of() {
        return EMPTY;
    }

    public static Short2BooleanMultimap copyOf(Short2BooleanMultimap source) {
        if (source instanceof ImmutableShort2BooleanMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        Short2BooleanMultimap copy = new Short2BooleanListMultimap();
        source.forEach(copy::put);
        return new ImmutableShort2BooleanMultimap(copy);
    }

    public static Short2BooleanMultimap wrap(Short2BooleanMultimap target) {
        if (target instanceof ImmutableShort2BooleanMultimap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShort2BooleanMultimap(target);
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
    public boolean containsEntry(short key, boolean value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(short key) {
        return delegate.count(key);
    }

    @Override
    public BooleanCollection get(short key) {
        return ImmutableBooleanCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(short key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortBooleanPredicate filter) {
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
