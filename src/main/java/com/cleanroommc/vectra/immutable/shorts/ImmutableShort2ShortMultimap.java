/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.ShortShortConsumer;
import com.cleanroommc.vectra.api.function.ShortShortPredicate;
import com.cleanroommc.vectra.api.multimap.shorts.Short2ShortMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.multimap.shorts.Short2ShortListMultimap;
import com.cleanroommc.vectra.multimap.shorts.Short2ShortSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableShort2ShortMultimap implements Short2ShortMultimap, Immutable {

    private static final Short2ShortMultimap EMPTY = new ImmutableShort2ShortMultimap(new Short2ShortListMultimap());

    private final Short2ShortMultimap delegate;

    private ImmutableShort2ShortMultimap(Short2ShortMultimap delegate) {
        this.delegate = delegate;
    }

    public static Short2ShortMultimap of() {
        return EMPTY;
    }

    public static Short2ShortMultimap copyOf(Short2ShortMultimap source) {
        if (source instanceof ImmutableShort2ShortMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Short2ShortMultimap copy = source.hasDistinctValues()
                ? new Short2ShortSetMultimap()
                : new Short2ShortListMultimap();
        source.forEach(copy::put);
        return new ImmutableShort2ShortMultimap(copy);
    }

    public static Short2ShortMultimap wrap(Short2ShortMultimap target) {
        if (target instanceof ImmutableShort2ShortMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableShort2ShortMultimap(target);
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
    public boolean containsEntry(short key, short value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(short key) {
        return delegate.count(key);
    }

    @Override
    public ShortCollection get(short key) {
        return ImmutableShortCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(short key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortShortPredicate filter) {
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
