/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.set.ints.IntSortedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.ints.IntTreeSet;

import java.util.Collections;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

public final class ImmutableIntSortedSet implements IntSortedSet, Immutable {

    private final IntSortedSet delegate;

    private ImmutableIntSortedSet(IntSortedSet delegate) {
        this.delegate = delegate;
    }

    public static IntSortedSet of() {
        return new ImmutableIntSortedSet(new IntTreeSet());
    }

    public static IntSortedSet copyOf(IntCollection source) {
        if (source instanceof ImmutableIntSortedSet immutable) {
            return immutable;
        }
        IntTreeSet copy = new IntTreeSet(source instanceof IntSortedSet ordered ? ordered.comparator() : null);
        copy.addAll(source);
        return new ImmutableIntSortedSet(copy);
    }

    public static IntSortedSet wrap(IntSortedSet target) {
        if (target instanceof ImmutableIntSortedSet) {
            return target;
        }
        return new ImmutableIntSortedSet(target);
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
        return Collections.unmodifiableSet(delegate.asSet());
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
    public int removeFirstInt() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int removeLastInt() {
        throw new UnsupportedOperationException();
    }

    @Override
    public int floor(int value, int fallback) {
        return delegate.floor(value, fallback);
    }

    @Override
    public int ceiling(int value, int fallback) {
        return delegate.ceiling(value, fallback);
    }

    @Override
    public int lower(int value, int fallback) {
        return delegate.lower(value, fallback);
    }

    @Override
    public int higher(int value, int fallback) {
        return delegate.higher(value, fallback);
    }

    @Override
    public IntComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public IntSortedSet reversed() {
        return new ImmutableIntSortedSet(delegate.reversed());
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
