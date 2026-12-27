/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.queue.ints.IntSequence;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.ints.IntArrayDeque;

import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

public final class ImmutableIntSequence implements IntSequence, Immutable {

    private static final IntSequence EMPTY = new ImmutableIntSequence(new IntArrayDeque());

    private final IntSequence delegate;

    private ImmutableIntSequence(IntSequence delegate) {
        this.delegate = delegate;
    }

    public static IntSequence of() {
        return EMPTY;
    }

    public static IntSequence copyOf(IntCollection source) {
        if (source instanceof ImmutableIntSequence immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableIntSequence(new IntArrayDeque(source));
    }

    public static IntSequence wrap(IntSequence target) {
        if (target instanceof ImmutableIntSequence) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntSequence(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(int value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(int... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(IntCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntIterator iterator() {
        IntIterator it = delegate.iterator();
        return new IntIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public int nextInt() {
                return it.nextInt();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(IntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(IntPredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(IntPredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(IntCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(int... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(IntCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(int... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return delegate.intStream();
    }

    @Override
    public int[] toIntArray() {
        return delegate.toIntArray();
    }

    @Override
    public int firstInt() {
        return delegate.firstInt();
    }

    @Override
    public int lastInt() {
        return delegate.lastInt();
    }

    @Override
    public void addFirst(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLast(int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeFirstInt() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeLastInt() {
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
