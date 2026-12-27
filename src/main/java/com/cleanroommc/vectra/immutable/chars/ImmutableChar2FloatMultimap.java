/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.floats.FloatCollection;
import com.cleanroommc.vectra.api.function.CharFloatConsumer;
import com.cleanroommc.vectra.api.function.CharFloatPredicate;
import com.cleanroommc.vectra.api.multimap.chars.Char2FloatMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.floats.ImmutableFloatCollection;
import com.cleanroommc.vectra.multimap.chars.Char2FloatListMultimap;
import com.cleanroommc.vectra.multimap.chars.Char2FloatSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableChar2FloatMultimap implements Char2FloatMultimap, Immutable {

    private static final Char2FloatMultimap EMPTY = new ImmutableChar2FloatMultimap(new Char2FloatListMultimap());

    private final Char2FloatMultimap delegate;

    private ImmutableChar2FloatMultimap(Char2FloatMultimap delegate) {
        this.delegate = delegate;
    }

    public static Char2FloatMultimap of() {
        return EMPTY;
    }

    public static Char2FloatMultimap copyOf(Char2FloatMultimap source) {
        if (source instanceof ImmutableChar2FloatMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Char2FloatMultimap copy = source.hasDistinctValues()
                ? new Char2FloatSetMultimap()
                : new Char2FloatListMultimap();
        source.forEach(copy::put);
        return new ImmutableChar2FloatMultimap(copy);
    }

    public static Char2FloatMultimap wrap(Char2FloatMultimap target) {
        if (target instanceof ImmutableChar2FloatMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableChar2FloatMultimap(target);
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
    public boolean containsEntry(char key, float value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(char key) {
        return delegate.count(key);
    }

    @Override
    public FloatCollection get(char key) {
        return ImmutableFloatCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(char key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharFloatPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharFloatPredicate filter) {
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
