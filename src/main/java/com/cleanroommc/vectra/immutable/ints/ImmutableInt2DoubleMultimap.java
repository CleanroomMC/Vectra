/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.IntDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntDoublePredicate;
import com.cleanroommc.vectra.api.multimap.ints.Int2DoubleMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleCollection;
import com.cleanroommc.vectra.multimap.ints.Int2DoubleListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2DoubleSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableInt2DoubleMultimap implements Int2DoubleMultimap, Immutable {

    private static final Int2DoubleMultimap EMPTY = new ImmutableInt2DoubleMultimap(new Int2DoubleListMultimap());

    private final Int2DoubleMultimap delegate;

    private ImmutableInt2DoubleMultimap(Int2DoubleMultimap delegate) {
        this.delegate = delegate;
    }

    public static Int2DoubleMultimap of() {
        return EMPTY;
    }

    public static Int2DoubleMultimap copyOf(Int2DoubleMultimap source) {
        if (source instanceof ImmutableInt2DoubleMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Int2DoubleMultimap copy = source.hasDistinctValues()
                ? new Int2DoubleSetMultimap()
                : new Int2DoubleListMultimap();
        source.forEach(copy::put);
        return new ImmutableInt2DoubleMultimap(copy);
    }

    public static Int2DoubleMultimap wrap(Int2DoubleMultimap target) {
        if (target instanceof ImmutableInt2DoubleMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableInt2DoubleMultimap(target);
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
    public boolean containsEntry(int key, double value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(int key) {
        return delegate.count(key);
    }

    @Override
    public DoubleCollection get(int key) {
        return ImmutableDoubleCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(int key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntDoublePredicate filter) {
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
