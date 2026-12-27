/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.collection.shorts.ShortCollection;
import com.cleanroommc.vectra.api.collection.shorts.ShortIterator;
import com.cleanroommc.vectra.api.function.ShortComparator;
import com.cleanroommc.vectra.api.function.ShortConsumer;
import com.cleanroommc.vectra.api.function.ShortPredicate;
import com.cleanroommc.vectra.api.set.shorts.ShortSortedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.shorts.ShortTreeSet;

import java.util.Collections;
import java.util.Set;
import java.util.stream.IntStream;

public final class ImmutableShortSortedSet implements ShortSortedSet, Immutable {

    private final ShortSortedSet delegate;

    private ImmutableShortSortedSet(ShortSortedSet delegate) {
        this.delegate = delegate;
    }

    public static ShortSortedSet of() {
        return new ImmutableShortSortedSet(new ShortTreeSet());
    }

    public static ShortSortedSet copyOf(ShortCollection source) {
        if (source instanceof ImmutableShortSortedSet immutable) {
            return immutable;
        }
        ShortTreeSet copy = new ShortTreeSet(source instanceof ShortSortedSet ordered ? ordered.comparator() : null);
        copy.addAll(source);
        return new ImmutableShortSortedSet(copy);
    }

    public static ShortSortedSet wrap(ShortSortedSet target) {
        if (target instanceof ImmutableShortSortedSet) {
            return target;
        }
        return new ImmutableShortSortedSet(target);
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
    public Set<Short> asSet() {
        return Collections.unmodifiableSet(delegate.asSet());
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
    public short removeFirstShort() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short removeLastShort() {
        throw new UnsupportedOperationException();
    }

    @Override
    public short floor(short value, short fallback) {
        return delegate.floor(value, fallback);
    }

    @Override
    public short ceiling(short value, short fallback) {
        return delegate.ceiling(value, fallback);
    }

    @Override
    public short lower(short value, short fallback) {
        return delegate.lower(value, fallback);
    }

    @Override
    public short higher(short value, short fallback) {
        return delegate.higher(value, fallback);
    }

    @Override
    public ShortComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public ShortSortedSet reversed() {
        return new ImmutableShortSortedSet(delegate.reversed());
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
