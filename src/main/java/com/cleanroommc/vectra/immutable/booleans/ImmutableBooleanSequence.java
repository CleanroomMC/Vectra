/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.booleans;

import com.cleanroommc.vectra.api.collection.booleans.BooleanCollection;
import com.cleanroommc.vectra.api.collection.booleans.BooleanIterator;
import com.cleanroommc.vectra.api.function.BooleanConsumer;
import com.cleanroommc.vectra.api.function.BooleanPredicate;
import com.cleanroommc.vectra.api.queue.booleans.BooleanSequence;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.booleans.BooleanArrayDeque;

import java.util.stream.IntStream;

public final class ImmutableBooleanSequence implements BooleanSequence, Immutable {

    private static final BooleanSequence EMPTY = new ImmutableBooleanSequence(new BooleanArrayDeque());

    private final BooleanSequence delegate;

    private ImmutableBooleanSequence(BooleanSequence delegate) {
        this.delegate = delegate;
    }

    public static BooleanSequence of() {
        return EMPTY;
    }

    public static BooleanSequence copyOf(BooleanCollection source) {
        if (source instanceof ImmutableBooleanSequence immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableBooleanSequence(new BooleanArrayDeque(source));
    }

    public static BooleanSequence wrap(BooleanSequence target) {
        if (target instanceof ImmutableBooleanSequence) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableBooleanSequence(target);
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
    public boolean firstBoolean() {
        return delegate.firstBoolean();
    }

    @Override
    public boolean lastBoolean() {
        return delegate.lastBoolean();
    }

    @Override
    public void addFirst(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLast(boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeFirstBoolean() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeLastBoolean() {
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
