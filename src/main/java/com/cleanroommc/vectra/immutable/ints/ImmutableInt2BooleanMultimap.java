/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.IntBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntBooleanPredicate;
import com.cleanroommc.vectra.api.multimap.ints.Int2BooleanMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanCollection;
import com.cleanroommc.vectra.multimap.ints.Int2BooleanListMultimap;

import java.util.stream.IntStream;

public final class ImmutableInt2BooleanMultimap implements Int2BooleanMultimap, Immutable {

    private static final Int2BooleanMultimap EMPTY = new ImmutableInt2BooleanMultimap(new Int2BooleanListMultimap());

    private final Int2BooleanMultimap delegate;

    private ImmutableInt2BooleanMultimap(Int2BooleanMultimap delegate) {
        this.delegate = delegate;
    }

    public static Int2BooleanMultimap of() {
        return EMPTY;
    }

    public static Int2BooleanMultimap copyOf(Int2BooleanMultimap source) {
        if (source instanceof ImmutableInt2BooleanMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        Int2BooleanMultimap copy = new Int2BooleanListMultimap();
        source.forEach(copy::put);
        return new ImmutableInt2BooleanMultimap(copy);
    }

    public static Int2BooleanMultimap wrap(Int2BooleanMultimap target) {
        if (target instanceof ImmutableInt2BooleanMultimap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableInt2BooleanMultimap(target);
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
    public boolean containsEntry(int key, boolean value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(int key) {
        return delegate.count(key);
    }

    @Override
    public BooleanCollection get(int key) {
        return ImmutableBooleanCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(int key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntBooleanPredicate filter) {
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
