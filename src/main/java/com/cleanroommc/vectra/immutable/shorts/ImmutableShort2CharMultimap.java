/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.ShortCharConsumer;
import com.cleanroommc.vectra.api.function.ShortCharPredicate;
import com.cleanroommc.vectra.api.multimap.shorts.Short2CharMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.chars.ImmutableCharCollection;
import com.cleanroommc.vectra.multimap.shorts.Short2CharListMultimap;
import com.cleanroommc.vectra.multimap.shorts.Short2CharSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableShort2CharMultimap implements Short2CharMultimap, Immutable {

    private static final Short2CharMultimap EMPTY = new ImmutableShort2CharMultimap(new Short2CharListMultimap());

    private final Short2CharMultimap delegate;

    private ImmutableShort2CharMultimap(Short2CharMultimap delegate) {
        this.delegate = delegate;
    }

    public static Short2CharMultimap of() {
        return EMPTY;
    }

    public static Short2CharMultimap copyOf(Short2CharMultimap source) {
        if (source instanceof ImmutableShort2CharMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Short2CharMultimap copy = source.hasDistinctValues()
                ? new Short2CharSetMultimap()
                : new Short2CharListMultimap();
        source.forEach(copy::put);
        return new ImmutableShort2CharMultimap(copy);
    }

    public static Short2CharMultimap wrap(Short2CharMultimap target) {
        if (target instanceof ImmutableShort2CharMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableShort2CharMultimap(target);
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
    public boolean containsEntry(short key, char value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(short key) {
        return delegate.count(key);
    }

    @Override
    public CharCollection get(short key) {
        return ImmutableCharCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(short key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(short key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortCharPredicate filter) {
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
