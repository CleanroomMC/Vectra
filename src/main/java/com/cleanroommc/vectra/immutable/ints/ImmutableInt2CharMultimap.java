/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.IntCharConsumer;
import com.cleanroommc.vectra.api.function.IntCharPredicate;
import com.cleanroommc.vectra.api.multimap.ints.Int2CharMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharCollection;
import com.cleanroommc.vectra.multimap.ints.Int2CharListMultimap;
import com.cleanroommc.vectra.multimap.ints.Int2CharSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableInt2CharMultimap implements Int2CharMultimap, Immutable {

    private static final Int2CharMultimap EMPTY = new ImmutableInt2CharMultimap(new Int2CharListMultimap());

    private final Int2CharMultimap delegate;

    private ImmutableInt2CharMultimap(Int2CharMultimap delegate) {
        this.delegate = delegate;
    }

    public static Int2CharMultimap of() {
        return EMPTY;
    }

    public static Int2CharMultimap copyOf(Int2CharMultimap source) {
        if (source instanceof ImmutableInt2CharMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Int2CharMultimap copy = source.hasDistinctValues() ? new Int2CharSetMultimap() : new Int2CharListMultimap();
        source.forEach(copy::put);
        return new ImmutableInt2CharMultimap(copy);
    }

    public static Int2CharMultimap wrap(Int2CharMultimap target) {
        if (target instanceof ImmutableInt2CharMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableInt2CharMultimap(target);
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
    public boolean containsEntry(int key, char value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(int key) {
        return delegate.count(key);
    }

    @Override
    public CharCollection get(int key) {
        return ImmutableCharCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(int key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(int key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntCharPredicate filter) {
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
