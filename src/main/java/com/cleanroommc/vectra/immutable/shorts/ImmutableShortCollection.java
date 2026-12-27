/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.list.shorts.ShortArrayList;

import java.util.stream.IntStream;

public final class ImmutableShortCollection implements ShortCollection, Immutable {

    private static final ShortCollection EMPTY = new ImmutableShortCollection(new ShortArrayList());

    private final ShortCollection delegate;

    private ImmutableShortCollection(ShortCollection delegate) {
        this.delegate = delegate;
    }

    public static ShortCollection of() {
        return EMPTY;
    }

    public static ShortCollection copyOf(ShortCollection source) {
        if (source instanceof ImmutableShortCollection immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableShortCollection(new ShortArrayList(source));
    }

    public static ShortCollection wrap(ShortCollection target) {
        if (target instanceof ImmutableShortCollection) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortCollection(target);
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
