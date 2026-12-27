/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.ShortFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatPredicate;
import com.cleanroommc.vectra.api.multimap.shorts.Short2FloatMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatCollection;
import com.cleanroommc.vectra.multimap.shorts.Short2FloatListMultimap;
import com.cleanroommc.vectra.multimap.shorts.Short2FloatSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableShort2FloatMultimap implements Short2FloatMultimap, Immutable {

    private static final Short2FloatMultimap EMPTY = new ImmutableShort2FloatMultimap(new Short2FloatListMultimap());

    private final Short2FloatMultimap delegate;

    private ImmutableShort2FloatMultimap(Short2FloatMultimap delegate) {
        this.delegate = delegate;
    }

    public static Short2FloatMultimap of() {
        return EMPTY;
    }

    public static Short2FloatMultimap copyOf(Short2FloatMultimap source) {
        if (source instanceof ImmutableShort2FloatMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Short2FloatMultimap copy = source.hasDistinctValues()
                ? new Short2FloatSetMultimap()
                : new Short2FloatListMultimap();
        source.forEach(copy::put);
        return new ImmutableShort2FloatMultimap(copy);
    }

    public static Short2FloatMultimap wrap(Short2FloatMultimap target) {
        if (target instanceof ImmutableShort2FloatMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableShort2FloatMultimap(target);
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
    public boolean containsEntry(short key, float value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(short key) {
        return delegate.count(key);
    }

    @Override
    public FloatCollection get(short key) {
        return ImmutableFloatCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(short key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortFloatPredicate filter) {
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
