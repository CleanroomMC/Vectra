/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.function.CharShortConsumer;
import com.cleanroommc.vectra.api.function.CharShortPredicate;
import com.cleanroommc.vectra.api.multimap.chars.Char2ShortMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.shorts.ImmutableShortCollection;
import com.cleanroommc.vectra.multimap.chars.Char2ShortListMultimap;
import com.cleanroommc.vectra.multimap.chars.Char2ShortSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableChar2ShortMultimap implements Char2ShortMultimap, Immutable {

    private static final Char2ShortMultimap EMPTY = new ImmutableChar2ShortMultimap(new Char2ShortListMultimap());

    private final Char2ShortMultimap delegate;

    private ImmutableChar2ShortMultimap(Char2ShortMultimap delegate) {
        this.delegate = delegate;
    }

    public static Char2ShortMultimap of() {
        return EMPTY;
    }

    public static Char2ShortMultimap copyOf(Char2ShortMultimap source) {
        if (source instanceof ImmutableChar2ShortMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Char2ShortMultimap copy = source.hasDistinctValues()
                ? new Char2ShortSetMultimap()
                : new Char2ShortListMultimap();
        source.forEach(copy::put);
        return new ImmutableChar2ShortMultimap(copy);
    }

    public static Char2ShortMultimap wrap(Char2ShortMultimap target) {
        if (target instanceof ImmutableChar2ShortMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableChar2ShortMultimap(target);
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
    public boolean containsKey(char key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsEntry(char key, short value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(char key) {
        return delegate.count(key);
    }

    @Override
    public ShortCollection get(char key) {
        return ImmutableShortCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(char key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharShortPredicate filter) {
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
