/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.function.CharBooleanConsumer;
import com.cleanroommc.vectra.api.function.CharBooleanPredicate;
import com.cleanroommc.vectra.api.multimap.chars.Char2BooleanMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.booleans.ImmutableBooleanCollection;
import com.cleanroommc.vectra.multimap.chars.Char2BooleanListMultimap;

import java.util.stream.IntStream;

public final class ImmutableChar2BooleanMultimap implements Char2BooleanMultimap, Immutable {

    private static final Char2BooleanMultimap EMPTY = new ImmutableChar2BooleanMultimap(new Char2BooleanListMultimap());

    private final Char2BooleanMultimap delegate;

    private ImmutableChar2BooleanMultimap(Char2BooleanMultimap delegate) {
        this.delegate = delegate;
    }

    public static Char2BooleanMultimap of() {
        return EMPTY;
    }

    public static Char2BooleanMultimap copyOf(Char2BooleanMultimap source) {
        if (source instanceof ImmutableChar2BooleanMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        Char2BooleanMultimap copy = new Char2BooleanListMultimap();
        source.forEach(copy::put);
        return new ImmutableChar2BooleanMultimap(copy);
    }

    public static Char2BooleanMultimap wrap(Char2BooleanMultimap target) {
        if (target instanceof ImmutableChar2BooleanMultimap) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableChar2BooleanMultimap(target);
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
    public boolean containsEntry(char key, boolean value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(char key) {
        return delegate.count(key);
    }

    @Override
    public BooleanCollection get(char key) {
        return ImmutableBooleanCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(char key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharBooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharBooleanPredicate filter) {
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
