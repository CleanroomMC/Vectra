/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.api.queue.shorts.ShortSequence;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.shorts.ShortArrayDeque;

import java.util.stream.IntStream;

public final class ImmutableShortSequence implements ShortSequence, Immutable {

    private static final ShortSequence EMPTY = new ImmutableShortSequence(new ShortArrayDeque());

    private final ShortSequence delegate;

    private ImmutableShortSequence(ShortSequence delegate) {
        this.delegate = delegate;
    }

    public static ShortSequence of() {
        return EMPTY;
    }

    public static ShortSequence copyOf(ShortCollection source) {
        if (source instanceof ImmutableShortSequence immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShortSequence(new ShortArrayDeque(source));
    }

    public static ShortSequence wrap(ShortSequence target) {
        if (target instanceof ImmutableShortSequence) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortSequence(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(short value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(short... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(ShortCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ShortIterator iterator() {
        ShortIterator it = delegate.iterator();
        return new ShortIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public short nextShort() {
                return it.nextShort();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(ShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(ShortPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(ShortPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(ShortCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(short... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(ShortCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(short... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return delegate.intStream();
    }

    @Override
    public short[] toShortArray() {
        return delegate.toShortArray();
    }

    @Override
    public short firstShort() {
        return delegate.firstShort();
    }

    @Override
    public short lastShort() {
        return delegate.lastShort();
    }

    @Override
    public void addFirst(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLast(short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short removeFirstShort() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short removeLastShort() {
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
