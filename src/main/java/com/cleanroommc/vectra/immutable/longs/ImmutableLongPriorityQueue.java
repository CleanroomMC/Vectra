/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.queue.longs.LongPriorityQueue;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.longs.LongHeapPriorityQueue;

import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;

public final class ImmutableLongPriorityQueue implements LongPriorityQueue, Immutable {

    private final LongPriorityQueue delegate;

    private ImmutableLongPriorityQueue(LongPriorityQueue delegate) {
        this.delegate = delegate;
    }

    public static LongPriorityQueue of() {
        return new ImmutableLongPriorityQueue(new LongHeapPriorityQueue());
    }

    public static LongPriorityQueue copyOf(LongCollection source) {
        if (source instanceof ImmutableLongPriorityQueue immutable) {
            return immutable;
        }
        LongHeapPriorityQueue copy = new LongHeapPriorityQueue(source instanceof LongPriorityQueue ordered
                        ? ordered.comparator()
                        : null);
        copy.addAll(source);
        return new ImmutableLongPriorityQueue(copy);
    }

    public static LongPriorityQueue wrap(LongPriorityQueue target) {
        if (target instanceof ImmutableLongPriorityQueue) {
            return target;
        }
        return new ImmutableLongPriorityQueue(target);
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
    public long removeFirstLong() {
        throw new UnsupportedOperationException();
    }

    @Override
    public LongComparator comparator() {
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
