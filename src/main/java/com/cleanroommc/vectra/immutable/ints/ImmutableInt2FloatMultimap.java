/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.IntFloatConsumer;
import com.cleanroommc.vectra.api.function.IntFloatPredicate;
import com.cleanroommc.vectra.api.multimap.ints.Int2FloatMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatCollection;
import com.cleanroommc.vectra.multimap.ints.Int2FloatListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2FloatSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableInt2FloatMultimap implements Int2FloatMultimap, Immutable {

    private static final Int2FloatMultimap EMPTY = new ImmutableInt2FloatMultimap(new Int2FloatListMultimap());

    private final Int2FloatMultimap delegate;

    private ImmutableInt2FloatMultimap(Int2FloatMultimap delegate) {
        this.delegate = delegate;
    }

    public static Int2FloatMultimap of() {
        return EMPTY;
    }

    public static Int2FloatMultimap copyOf(Int2FloatMultimap source) {
        if (source instanceof ImmutableInt2FloatMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Int2FloatMultimap copy = source.hasDistinctValues() ? new Int2FloatSetMultimap() : new Int2FloatListMultimap();
        source.forEach(copy::put);
        return new ImmutableInt2FloatMultimap(copy);
    }

    public static Int2FloatMultimap wrap(Int2FloatMultimap target) {
        if (target instanceof ImmutableInt2FloatMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableInt2FloatMultimap(target);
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
    public boolean containsEntry(int key, float value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(int key) {
        return delegate.count(key);
    }

    @Override
    public FloatCollection get(int key) {
        return ImmutableFloatCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(int key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntFloatPredicate filter) {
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
