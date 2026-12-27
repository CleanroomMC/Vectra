/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.list.bytes.ByteArrayList;

import java.util.stream.IntStream;

public final class ImmutableByteCollection implements ByteCollection, Immutable {

    private static final ByteCollection EMPTY = new ImmutableByteCollection(new ByteArrayList());

    private final ByteCollection delegate;

    private ImmutableByteCollection(ByteCollection delegate) {
        this.delegate = delegate;
    }

    public static ByteCollection of() {
        return EMPTY;
    }

    public static ByteCollection copyOf(ByteCollection source) {
        if (source instanceof ImmutableByteCollection immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByteCollection(new ByteArrayList(source));
    }

    public static ByteCollection wrap(ByteCollection target) {
        if (target instanceof ImmutableByteCollection) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteCollection(target);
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
