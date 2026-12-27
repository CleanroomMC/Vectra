/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.collection.longs.LongCollection;
import com.cleanroommc.vectra.api.collection.longs.LongIterator;
import com.cleanroommc.vectra.api.function.LongComparator;
import com.cleanroommc.vectra.api.set.longs.LongSortedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.longs.LongTreeSet;

import java.util.Collections;
import java.util.Set;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.stream.LongStream;

public final class ImmutableLongSortedSet implements LongSortedSet, Immutable {

    private final LongSortedSet delegate;

    private ImmutableLongSortedSet(LongSortedSet delegate) {
        this.delegate = delegate;
    }

    public static LongSortedSet of() {
        return new ImmutableLongSortedSet(new LongTreeSet());
    }

    public static LongSortedSet copyOf(LongCollection source) {
        if (source instanceof ImmutableLongSortedSet immutable) {
            return immutable;
        }
        LongTreeSet copy = new LongTreeSet(source instanceof LongSortedSet ordered ? ordered.comparator() : null);
        copy.addAll(source);
        return new ImmutableLongSortedSet(copy);
    }

    public static LongSortedSet wrap(LongSortedSet target) {
        if (target instanceof ImmutableLongSortedSet) {
            return target;
        }
        return new ImmutableLongSortedSet(target);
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
    public Set<Long> asSet() {
        return Collections.unmodifiableSet(delegate.asSet());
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
    public long removeFirstLong() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long removeLastLong() {
        throw new UnsupportedOperationException();
    }

    @Override
    public long floor(long value, long fallback) {
        return delegate.floor(value, fallback);
    }

    @Override
    public long ceiling(long value, long fallback) {
        return delegate.ceiling(value, fallback);
    }

    @Override
    public long lower(long value, long fallback) {
        return delegate.lower(value, fallback);
    }

    @Override
    public long higher(long value, long fallback) {
        return delegate.higher(value, fallback);
    }

    @Override
    public LongComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public LongSortedSet reversed() {
        return new ImmutableLongSortedSet(delegate.reversed());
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
