/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.collection.bytes.ByteCollection;
import com.cleanroommc.vectra.api.collection.bytes.ByteIterator;
import com.cleanroommc.vectra.api.function.ByteConsumer;
import com.cleanroommc.vectra.api.function.BytePredicate;
import com.cleanroommc.vectra.api.queue.bytes.ByteSequence;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.bytes.ByteArrayDeque;

import java.util.stream.IntStream;

public final class ImmutableByteSequence implements ByteSequence, Immutable {

    private static final ByteSequence EMPTY = new ImmutableByteSequence(new ByteArrayDeque());

    private final ByteSequence delegate;

    private ImmutableByteSequence(ByteSequence delegate) {
        this.delegate = delegate;
    }

    public static ByteSequence of() {
        return EMPTY;
    }

    public static ByteSequence copyOf(ByteCollection source) {
        if (source instanceof ImmutableByteSequence immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        return new ImmutableByteSequence(new ByteArrayDeque(source));
    }

    public static ByteSequence wrap(ByteSequence target) {
        if (target instanceof ImmutableByteSequence) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteSequence(target);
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
    public byte firstByte() {
        return delegate.firstByte();
    }

    @Override
    public byte lastByte() {
        return delegate.lastByte();
    }

    @Override
    public void addFirst(byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void addLast(byte value) {
        throw new UnsupportedOperationException();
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
