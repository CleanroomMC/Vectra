/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.function.CharLongConsumer;
import com.cleanroommc.vectra.api.function.CharLongPredicate;
import com.cleanroommc.vectra.api.multimap.chars.Char2LongMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.longs.ImmutableLongCollection;
import com.cleanroommc.vectra.multimap.chars.Char2LongListMultimap;
import com.cleanroommc.vectra.multimap.chars.Char2LongSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableChar2LongMultimap implements Char2LongMultimap, Immutable {

    private static final Char2LongMultimap EMPTY = new ImmutableChar2LongMultimap(new Char2LongListMultimap());

    private final Char2LongMultimap delegate;

    private ImmutableChar2LongMultimap(Char2LongMultimap delegate) {
        this.delegate = delegate;
    }

    public static Char2LongMultimap of() {
        return EMPTY;
    }

    public static Char2LongMultimap copyOf(Char2LongMultimap source) {
        if (source instanceof ImmutableChar2LongMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Char2LongMultimap copy = source.hasDistinctValues() ? new Char2LongSetMultimap() : new Char2LongListMultimap();
        source.forEach(copy::put);
        return new ImmutableChar2LongMultimap(copy);
    }

    public static Char2LongMultimap wrap(Char2LongMultimap target) {
        if (target instanceof ImmutableChar2LongMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableChar2LongMultimap(target);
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
    public boolean containsEntry(char key, long value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(char key) {
        return delegate.count(key);
    }

    @Override
    public LongCollection get(char key) {
        return ImmutableLongCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(char key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharLongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharLongPredicate filter) {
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
