/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.IntShortConsumer;
import com.cleanroommc.vectra.api.function.IntShortPredicate;
import com.cleanroommc.vectra.api.multimap.ints.Int2ShortMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShortCollection;
import com.cleanroommc.vectra.multimap.ints.Int2ShortListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2ShortSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableInt2ShortMultimap implements Int2ShortMultimap, Immutable {

    private static final Int2ShortMultimap EMPTY = new ImmutableInt2ShortMultimap(new Int2ShortListMultimap());

    private final Int2ShortMultimap delegate;

    private ImmutableInt2ShortMultimap(Int2ShortMultimap delegate) {
        this.delegate = delegate;
    }

    public static Int2ShortMultimap of() {
        return EMPTY;
    }

    public static Int2ShortMultimap copyOf(Int2ShortMultimap source) {
        if (source instanceof ImmutableInt2ShortMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Int2ShortMultimap copy = source.hasDistinctValues() ? new Int2ShortSetMultimap() : new Int2ShortListMultimap();
        source.forEach(copy::put);
        return new ImmutableInt2ShortMultimap(copy);
    }

    public static Int2ShortMultimap wrap(Int2ShortMultimap target) {
        if (target instanceof ImmutableInt2ShortMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableInt2ShortMultimap(target);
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
    public boolean containsEntry(int key, short value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(int key) {
        return delegate.count(key);
    }

    @Override
    public ShortCollection get(int key) {
        return ImmutableShortCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(int key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntShortPredicate filter) {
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
