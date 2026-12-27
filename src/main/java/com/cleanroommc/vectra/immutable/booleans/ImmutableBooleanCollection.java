/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.booleans;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.collection.booleans.BooleanIterator;
import com.cleanroommc.vectra.api.function.BooleanConsumer;
import com.cleanroommc.vectra.api.function.BooleanPredicate;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.list.booleans.BooleanArrayList;

import java.util.stream.IntStream;

public final class ImmutableBooleanCollection implements BooleanCollection, Immutable {

    private static final BooleanCollection EMPTY = new ImmutableBooleanCollection(new BooleanArrayList());

    private final BooleanCollection delegate;

    private ImmutableBooleanCollection(BooleanCollection delegate) {
        this.delegate = delegate;
    }

    public static BooleanCollection of() {
        return EMPTY;
    }

    public static BooleanCollection copyOf(BooleanCollection source) {
        if (source instanceof ImmutableBooleanCollection immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableBooleanCollection(new BooleanArrayList(source));
    }

    public static BooleanCollection wrap(BooleanCollection target) {
        if (target instanceof ImmutableBooleanCollection) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableBooleanCollection(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(boolean value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(boolean... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(BooleanCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public BooleanIterator iterator() {
        BooleanIterator it = delegate.iterator();
        return new BooleanIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public boolean nextBoolean() {
                return it.nextBoolean();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(BooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(BooleanPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(BooleanPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(BooleanCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(boolean... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(BooleanCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(boolean... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return delegate.intStream();
    }

    @Override
    public boolean[] toBooleanArray() {
        return delegate.toBooleanArray();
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
