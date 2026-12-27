/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.ShortIntConsumer;
import com.cleanroommc.vectra.api.function.ShortIntPredicate;
import com.cleanroommc.vectra.api.multimap.shorts.Short2IntMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntCollection;
import com.cleanroommc.vectra.multimap.shorts.Short2IntListMultimap;
import com.cleanroommc.vectra.multimap.shorts.Short2IntSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableShort2IntMultimap implements Short2IntMultimap, Immutable {

    private static final Short2IntMultimap EMPTY = new ImmutableShort2IntMultimap(new Short2IntListMultimap());

    private final Short2IntMultimap delegate;

    private ImmutableShort2IntMultimap(Short2IntMultimap delegate) {
        this.delegate = delegate;
    }

    public static Short2IntMultimap of() {
        return EMPTY;
    }

    public static Short2IntMultimap copyOf(Short2IntMultimap source) {
        if (source instanceof ImmutableShort2IntMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Short2IntMultimap copy = source.hasDistinctValues() ? new Short2IntSetMultimap() : new Short2IntListMultimap();
        source.forEach(copy::put);
        return new ImmutableShort2IntMultimap(copy);
    }

    public static Short2IntMultimap wrap(Short2IntMultimap target) {
        if (target instanceof ImmutableShort2IntMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableShort2IntMultimap(target);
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
    public boolean containsKey(short key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(short key, int value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(short key) {
        return delegate.count(key);
    }

    @Override
    public IntCollection get(short key) {
        return ImmutableIntCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(short key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortIntPredicate filter) {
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
