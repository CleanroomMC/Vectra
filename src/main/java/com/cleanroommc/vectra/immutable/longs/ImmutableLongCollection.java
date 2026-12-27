/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.list.longs.LongArrayList;

import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;

public final class ImmutableLongCollection implements LongCollection, Immutable {

    private static final LongCollection EMPTY = new ImmutableLongCollection(new LongArrayList());

    private final LongCollection delegate;

    private ImmutableLongCollection(LongCollection delegate) {
        this.delegate = delegate;
    }

    public static LongCollection of() {
        return EMPTY;
    }

    public static LongCollection copyOf(LongCollection source) {
        if (source instanceof ImmutableLongCollection immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLongCollection(new LongArrayList(source));
    }

    public static LongCollection wrap(LongCollection target) {
        if (target instanceof ImmutableLongCollection) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongCollection(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(long value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(long... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(LongCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongIterator iterator() {
        LongIterator it = delegate.iterator();
        return new LongIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public long nextLong() {
                return it.nextLong();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(LongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(LongPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(LongPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(LongCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(long... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(LongCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(long... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongStream longStream() {
        return delegate.longStream();
    }

    @Override
    public long[] toLongArray() {
        return delegate.toLongArray();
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
