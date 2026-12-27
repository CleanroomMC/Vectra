/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.function.CharIntConsumer;
import com.cleanroommc.vectra.api.function.CharIntPredicate;
import com.cleanroommc.vectra.api.multimap.chars.Char2IntMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.ints.ImmutableIntCollection;
import com.cleanroommc.vectra.multimap.chars.Char2IntListMultimap;
import com.cleanroommc.vectra.multimap.chars.Char2IntSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableChar2IntMultimap implements Char2IntMultimap, Immutable {

    private static final Char2IntMultimap EMPTY = new ImmutableChar2IntMultimap(new Char2IntListMultimap());

    private final Char2IntMultimap delegate;

    private ImmutableChar2IntMultimap(Char2IntMultimap delegate) {
        this.delegate = delegate;
    }

    public static Char2IntMultimap of() {
        return EMPTY;
    }

    public static Char2IntMultimap copyOf(Char2IntMultimap source) {
        if (source instanceof ImmutableChar2IntMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Char2IntMultimap copy = source.hasDistinctValues() ? new Char2IntSetMultimap() : new Char2IntListMultimap();
        source.forEach(copy::put);
        return new ImmutableChar2IntMultimap(copy);
    }

    public static Char2IntMultimap wrap(Char2IntMultimap target) {
        if (target instanceof ImmutableChar2IntMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableChar2IntMultimap(target);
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
    public boolean containsEntry(char key, int value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(char key) {
        return delegate.count(key);
    }

    @Override
    public IntCollection get(char key) {
        return ImmutableIntCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(char key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharIntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharIntPredicate filter) {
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
