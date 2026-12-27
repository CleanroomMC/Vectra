/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.ShortLongConsumer;
import com.cleanroommc.vectra.api.function.ShortLongPredicate;
import com.cleanroommc.vectra.api.multimap.shorts.Short2LongMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongCollection;
import com.cleanroommc.vectra.multimap.shorts.Short2LongListMultimap;
import com.cleanroommc.vectra.multimap.shorts.Short2LongSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableShort2LongMultimap implements Short2LongMultimap, Immutable {

    private static final Short2LongMultimap EMPTY = new ImmutableShort2LongMultimap(new Short2LongListMultimap());

    private final Short2LongMultimap delegate;

    private ImmutableShort2LongMultimap(Short2LongMultimap delegate) {
        this.delegate = delegate;
    }

    public static Short2LongMultimap of() {
        return EMPTY;
    }

    public static Short2LongMultimap copyOf(Short2LongMultimap source) {
        if (source instanceof ImmutableShort2LongMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Short2LongMultimap copy = source.hasDistinctValues()
                ? new Short2LongSetMultimap()
                : new Short2LongListMultimap();
        source.forEach(copy::put);
        return new ImmutableShort2LongMultimap(copy);
    }

    public static Short2LongMultimap wrap(Short2LongMultimap target) {
        if (target instanceof ImmutableShort2LongMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableShort2LongMultimap(target);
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
    public boolean containsEntry(short key, long value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(short key) {
        return delegate.count(key);
    }

    @Override
    public LongCollection get(short key) {
        return ImmutableLongCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(short key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortLongPredicate filter) {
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
