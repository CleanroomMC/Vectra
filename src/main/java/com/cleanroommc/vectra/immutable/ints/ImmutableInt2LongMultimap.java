/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.IntLongConsumer;
import com.cleanroommc.vectra.api.function.IntLongPredicate;
import com.cleanroommc.vectra.api.multimap.ints.Int2LongMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongCollection;
import com.cleanroommc.vectra.multimap.ints.Int2LongListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2LongSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableInt2LongMultimap implements Int2LongMultimap, Immutable {

    private static final Int2LongMultimap EMPTY = new ImmutableInt2LongMultimap(new Int2LongListMultimap());

    private final Int2LongMultimap delegate;

    private ImmutableInt2LongMultimap(Int2LongMultimap delegate) {
        this.delegate = delegate;
    }

    public static Int2LongMultimap of() {
        return EMPTY;
    }

    public static Int2LongMultimap copyOf(Int2LongMultimap source) {
        if (source instanceof ImmutableInt2LongMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Int2LongMultimap copy = source.hasDistinctValues() ? new Int2LongSetMultimap() : new Int2LongListMultimap();
        source.forEach(copy::put);
        return new ImmutableInt2LongMultimap(copy);
    }

    public static Int2LongMultimap wrap(Int2LongMultimap target) {
        if (target instanceof ImmutableInt2LongMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableInt2LongMultimap(target);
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
    public boolean containsEntry(int key, long value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(int key) {
        return delegate.count(key);
    }

    @Override
    public LongCollection get(int key) {
        return ImmutableLongCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(int key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntLongPredicate filter) {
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
