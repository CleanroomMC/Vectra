/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.set.ints.IntSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.view.ints.IntSetView;

import java.util.Set;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

/**
 * Read-only copy of a bit set, which keeps one bit per value and iterates in ascending order.
 */
final class ImmutableIntBitSet implements IntSet, Immutable {

    private final IntSet delegate;

    ImmutableIntBitSet(IntSet delegate) {
        this.delegate = delegate;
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
    public Set<Integer> asSet() {
        return new IntSetView(this);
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
