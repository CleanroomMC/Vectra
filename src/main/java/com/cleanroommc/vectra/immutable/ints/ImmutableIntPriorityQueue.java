/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.collection.ints.IntCollection;
import com.cleanroommc.vectra.api.collection.ints.IntIterator;
import com.cleanroommc.vectra.api.function.IntComparator;
import com.cleanroommc.vectra.api.queue.ints.IntPriorityQueue;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.ints.IntHeapPriorityQueue;

import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

public final class ImmutableIntPriorityQueue implements IntPriorityQueue, Immutable {

    private final IntPriorityQueue delegate;

    private ImmutableIntPriorityQueue(IntPriorityQueue delegate) {
        this.delegate = delegate;
    }

    public static IntPriorityQueue of() {
        return new ImmutableIntPriorityQueue(new IntHeapPriorityQueue());
    }

    public static IntPriorityQueue copyOf(IntCollection source) {
        if (source instanceof ImmutableIntPriorityQueue immutable) {
            return immutable;
        }
        IntHeapPriorityQueue copy = new IntHeapPriorityQueue(source instanceof IntPriorityQueue ordered
                        ? ordered.comparator()
                        : null);
        copy.addAll(source);
        return new ImmutableIntPriorityQueue(copy);
    }

    public static IntPriorityQueue wrap(IntPriorityQueue target) {
        if (target instanceof ImmutableIntPriorityQueue) {
            return target;
        }
        return new ImmutableIntPriorityQueue(target);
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
    public int removeFirstInt() {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntComparator comparator() {
        return delegate.comparator();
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
