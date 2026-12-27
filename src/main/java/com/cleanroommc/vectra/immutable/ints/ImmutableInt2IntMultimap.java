/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.IntIntConsumer;
import com.cleanroommc.vectra.api.function.IntIntPredicate;
import com.cleanroommc.vectra.api.multimap.ints.Int2IntMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.multimap.ints.Int2IntListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2IntSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableInt2IntMultimap implements Int2IntMultimap, Immutable {

    private static final Int2IntMultimap EMPTY = new ImmutableInt2IntMultimap(new Int2IntListMultimap());

    private final Int2IntMultimap delegate;

    private ImmutableInt2IntMultimap(Int2IntMultimap delegate) {
        this.delegate = delegate;
    }

    public static Int2IntMultimap of() {
        return EMPTY;
    }

    public static Int2IntMultimap copyOf(Int2IntMultimap source) {
        if (source instanceof ImmutableInt2IntMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Int2IntMultimap copy = source.hasDistinctValues() ? new Int2IntSetMultimap() : new Int2IntListMultimap();
        source.forEach(copy::put);
        return new ImmutableInt2IntMultimap(copy);
    }

    public static Int2IntMultimap wrap(Int2IntMultimap target) {
        if (target instanceof ImmutableInt2IntMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableInt2IntMultimap(target);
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
    public boolean containsEntry(int key, int value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(int key) {
        return delegate.count(key);
    }

    @Override
    public IntCollection get(int key) {
        return ImmutableIntCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(int key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntIntPredicate filter) {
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
