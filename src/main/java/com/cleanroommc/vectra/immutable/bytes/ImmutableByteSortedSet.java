/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteComparator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.set.bytes.ByteSortedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.bytes.ByteTreeSet;

import java.util.Collections;
import java.util.Set;
import java.util.stream.IntStream;

public final class ImmutableByteSortedSet implements ByteSortedSet, Immutable {

    private final ByteSortedSet delegate;

    private ImmutableByteSortedSet(ByteSortedSet delegate) {
        this.delegate = delegate;
    }

    public static ByteSortedSet of() {
        return new ImmutableByteSortedSet(new ByteTreeSet());
    }

    public static ByteSortedSet copyOf(ByteCollection source) {
        if (source instanceof ImmutableByteSortedSet immutable) {
            return immutable;
        }
        ByteTreeSet copy = new ByteTreeSet(source instanceof ByteSortedSet ordered ? ordered.comparator() : null);
        copy.addAll(source);
        return new ImmutableByteSortedSet(copy);
    }

    public static ByteSortedSet wrap(ByteSortedSet target) {
        if (target instanceof ImmutableByteSortedSet) {
            return target;
        }
        return new ImmutableByteSortedSet(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean contains(byte value) {
        return delegate.contains(value);
    }

    @Override
    public boolean add(byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(byte... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean addAll(ByteCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeValue(byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ByteIterator iterator() {
        ByteIterator it = delegate.iterator();
        return new ByteIterator() {

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public byte nextByte() {
                return it.nextByte();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void forEach(ByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public boolean forEachWhile(BytePredicate action) {
        return delegate.forEachWhile(action);
    }

    @Override
    public boolean removeIf(BytePredicate filter) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(ByteCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean removeAll(byte... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(ByteCollection values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean retainAll(byte... values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public IntStream intStream() {
        return delegate.intStream();
    }

    @Override
    public byte[] toByteArray() {
        return delegate.toByteArray();
    }

    @Override
    public Set<Byte> asSet() {
        return Collections.unmodifiableSet(delegate.asSet());
    }

    @Override
    public byte firstByte() {
        return delegate.firstByte();
    }

    @Override
    public byte lastByte() {
        return delegate.lastByte();
    }

    @Override
    public byte removeFirstByte() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte removeLastByte() {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte floor(byte value, byte fallback) {
        return delegate.floor(value, fallback);
    }

    @Override
    public byte ceiling(byte value, byte fallback) {
        return delegate.ceiling(value, fallback);
    }

    @Override
    public byte lower(byte value, byte fallback) {
        return delegate.lower(value, fallback);
    }

    @Override
    public byte higher(byte value, byte fallback) {
        return delegate.higher(value, fallback);
    }

    @Override
    public ByteComparator comparator() {
        return delegate.comparator();
    }

    @Override
    public ByteSortedSet reversed() {
        return new ImmutableByteSortedSet(delegate.reversed());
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
