/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.queue.longs.LongSequence;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.longs.LongArrayDeque;

import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;

public final class ImmutableLongSequence implements LongSequence, Immutable {

    private static final LongSequence EMPTY = new ImmutableLongSequence(new LongArrayDeque());

    private final LongSequence delegate;

    private ImmutableLongSequence(LongSequence delegate) {
        this.delegate = delegate;
    }

    public static LongSequence of() {
        return EMPTY;
    }

    public static LongSequence copyOf(LongCollection source) {
        if (source instanceof ImmutableLongSequence immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableLongSequence(new LongArrayDeque(source));
    }

    public static LongSequence wrap(LongSequence target) {
        if (target instanceof ImmutableLongSequence) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongSequence(target);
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
    public long firstLong() {
        return delegate.firstLong();
    }

    @Override
    public long lastLong() {
        return delegate.lastLong();
    }

    @Override
    public void addFirst(long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLast(long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long removeFirstLong() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long removeLastLong() {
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
