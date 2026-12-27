/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.function.CharByteConsumer;
import com.cleanroommc.vectra.api.function.CharBytePredicate;
import com.cleanroommc.vectra.api.multimap.chars.Char2ByteMultimap;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.immutable.bytes.ImmutableByteCollection;
import com.cleanroommc.vectra.multimap.chars.Char2ByteListMultimap;
import com.cleanroommc.vectra.multimap.chars.Char2ByteSetMultimap;

import java.util.stream.IntStream;

public final class ImmutableChar2ByteMultimap implements Char2ByteMultimap, Immutable {

    private static final Char2ByteMultimap EMPTY = new ImmutableChar2ByteMultimap(new Char2ByteListMultimap());

    private final Char2ByteMultimap delegate;

    private ImmutableChar2ByteMultimap(Char2ByteMultimap delegate) {
        this.delegate = delegate;
    }

    public static Char2ByteMultimap of() {
        return EMPTY;
    }

    public static Char2ByteMultimap copyOf(Char2ByteMultimap source) {
        if (source instanceof ImmutableChar2ByteMultimap immutable) {
            return immutable;
        }
        if (source.isEmpty() && !source.hasDistinctValues()) {
            return of();
        }
        Char2ByteMultimap copy = source.hasDistinctValues() ? new Char2ByteSetMultimap() : new Char2ByteListMultimap();
        source.forEach(copy::put);
        return new ImmutableChar2ByteMultimap(copy);
    }

    public static Char2ByteMultimap wrap(Char2ByteMultimap target) {
        if (target instanceof ImmutableChar2ByteMultimap) {
            return target;
        }
        return target.isEmpty() && !target.hasDistinctValues() ? of() : new ImmutableChar2ByteMultimap(target);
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
    public boolean containsEntry(char key, byte value) {
        return delegate.containsEntry(key, value);
    }

    @Override
    public int count(char key) {
        return delegate.count(key);
    }

    @Override
    public ByteCollection get(char key) {
        return ImmutableByteCollection.wrap(delegate.get(key));
    }

    @Override
    public boolean put(char key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char key, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeAll(char key) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(CharBytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(CharBytePredicate filter) {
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
