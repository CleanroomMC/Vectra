/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.chars.CharCollection;
import com.cleanroommc.vectra.api.function.CharCharConsumer;
import com.cleanroommc.vectra.api.function.CharCharPredicate;
import com.cleanroommc.vectra.api.multimap.chars.Char2CharMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.multimap.chars.Char2CharListMultimap;
import com.cleanroommc.vectra.multimap.chars.Char2CharSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableChar2CharMultimap implements Char2CharMultimap, Immutable {

    private static final Char2CharMultimap EMPTY = new ImmutableChar2CharMultimap(new Char2CharListMultimap());

    private final Char2CharMultimap delegate;

    private ImmutableChar2CharMultimap(Char2CharMultimap delegate) {
        this.delegate = delegate;
    }

    public static Char2CharMultimap of() {
        return EMPTY;
    }

    public static Char2CharMultimap copyOf(Char2CharMultimap source) {
        if (source instanceof ImmutableChar2CharMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Char2CharMultimap copy = source.hasDistinctValues() ? new Char2CharSetMultimap() : new Char2CharListMultimap();
        source.forEach(copy::put);
        return new ImmutableChar2CharMultimap(copy);
    }

    public static Char2CharMultimap wrap(Char2CharMultimap target) {
        if (target instanceof ImmutableChar2CharMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableChar2CharMultimap(target);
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
    public boolean containsEntry(char key, char value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(char key) {
        return delegate.count(key);
    }

    @Override
    public CharCollection get(char key) {
        return ImmutableCharCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(char key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharCharPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharCharPredicate filter) {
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
