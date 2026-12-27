/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.set.bytes.ByteOrderedSet;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.set.bytes.ByteLinkedSet;

import java.util.Collections;
import java.util.Set;
import java.util.stream.IntStream;

public final class ImmutableByteOrderedSet implements ByteOrderedSet, Immutable {

    private static final ByteOrderedSet EMPTY = new ImmutableByteOrderedSet(new ByteLinkedSet());

    private final ByteOrderedSet delegate;

    private ImmutableByteOrderedSet(ByteOrderedSet delegate) {
        this.delegate = delegate;
    }

    public static ByteOrderedSet of() {
        return EMPTY;
    }

    public static ByteOrderedSet copyOf(ByteCollection source) {
        if (source instanceof ImmutableByteOrderedSet immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByteOrderedSet(new ByteLinkedSet(source));
    }

    public static ByteOrderedSet wrap(ByteOrderedSet target) {
        if (target instanceof ImmutableByteOrderedSet) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteOrderedSet(target);
    }

    @Override
    public ByteOrderedSet reversed() {
        return new ImmutableByteOrderedSet(delegate.reversed());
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
