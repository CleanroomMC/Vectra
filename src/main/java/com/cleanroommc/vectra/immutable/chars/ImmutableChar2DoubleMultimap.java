/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.doubles.DoubleCollection;
import com.cleanroommc.vectra.api.function.CharDoubleConsumer;
import com.cleanroommc.vectra.api.function.CharDoublePredicate;
import com.cleanroommc.vectra.api.multimap.chars.Char2DoubleMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.doubles.ImmutableDoubleCollection;
import com.cleanroommc.vectra.multimap.chars.Char2DoubleListMultimap;
import com.cleanroommc.vectra.multimap.chars.Char2DoubleSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableChar2DoubleMultimap implements Char2DoubleMultimap, Immutable {

    private static final Char2DoubleMultimap EMPTY = new ImmutableChar2DoubleMultimap(new Char2DoubleListMultimap());

    private final Char2DoubleMultimap delegate;

    private ImmutableChar2DoubleMultimap(Char2DoubleMultimap delegate) {
        this.delegate = delegate;
    }

    public static Char2DoubleMultimap of() {
        return EMPTY;
    }

    public static Char2DoubleMultimap copyOf(Char2DoubleMultimap source) {
        if (source instanceof ImmutableChar2DoubleMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Char2DoubleMultimap copy = source.hasDistinctValues()
                ? new Char2DoubleSetMultimap()
                : new Char2DoubleListMultimap();
        source.forEach(copy::put);
        return new ImmutableChar2DoubleMultimap(copy);
    }

    public static Char2DoubleMultimap wrap(Char2DoubleMultimap target) {
        if (target instanceof ImmutableChar2DoubleMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableChar2DoubleMultimap(target);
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
    public boolean containsEntry(char key, double value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(char key) {
        return delegate.count(key);
    }

    @Override
    public DoubleCollection get(char key) {
        return ImmutableDoubleCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(char key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharDoublePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharDoublePredicate filter) {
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
