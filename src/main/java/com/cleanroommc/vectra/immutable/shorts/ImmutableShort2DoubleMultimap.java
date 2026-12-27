/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.ShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortDoublePredicate;
import com.cleanroommc.vectra.api.multimap.shorts.Short2DoubleMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleCollection;
import com.cleanroommc.vectra.multimap.shorts.Short2DoubleListMultimap;
import com.cleanroommc.vectra.multimap.shorts.Short2DoubleSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableShort2DoubleMultimap implements Short2DoubleMultimap, Immutable {

    private static final Short2DoubleMultimap EMPTY = new ImmutableShort2DoubleMultimap(new Short2DoubleListMultimap());

    private final Short2DoubleMultimap delegate;

    private ImmutableShort2DoubleMultimap(Short2DoubleMultimap delegate) {
        this.delegate = delegate;
    }

    public static Short2DoubleMultimap of() {
        return EMPTY;
    }

    public static Short2DoubleMultimap copyOf(Short2DoubleMultimap source) {
        if (source instanceof ImmutableShort2DoubleMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Short2DoubleMultimap copy = source.hasDistinctValues()
                ? new Short2DoubleSetMultimap()
                : new Short2DoubleListMultimap();
        source.forEach(copy::put);
        return new ImmutableShort2DoubleMultimap(copy);
    }

    public static Short2DoubleMultimap wrap(Short2DoubleMultimap target) {
        if (target instanceof ImmutableShort2DoubleMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableShort2DoubleMultimap(target);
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
    public boolean containsEntry(short key, double value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(short key) {
        return delegate.count(key);
    }

    @Override
    public DoubleCollection get(short key) {
        return ImmutableDoubleCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(short key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortDoublePredicate filter) {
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
