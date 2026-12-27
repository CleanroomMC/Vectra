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
import com.cleanroommc.vectra.api.queue.bytes.BytePriorityQueue;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.queue.bytes.ByteHeapPriorityQueue;

import java.util.stream.IntStream;

public final class ImmutableBytePriorityQueue implements BytePriorityQueue, Immutable {

    private final BytePriorityQueue delegate;

    private ImmutableBytePriorityQueue(BytePriorityQueue delegate) {
        this.delegate = delegate;
    }

    public static BytePriorityQueue of() {
        return new ImmutableBytePriorityQueue(new ByteHeapPriorityQueue());
    }

    public static BytePriorityQueue copyOf(ByteCollection source) {
        if (source instanceof ImmutableBytePriorityQueue immutable) {
            return immutable;
        }
        ByteHeapPriorityQueue copy = new ByteHeapPriorityQueue(source instanceof BytePriorityQueue ordered
                        ? ordered.comparator()
                        : null);
        copy.addAll(source);
        return new ImmutableBytePriorityQueue(copy);
    }

    public static BytePriorityQueue wrap(BytePriorityQueue target) {
        if (target instanceof ImmutableBytePriorityQueue) {
            return target;
        }
        return new ImmutableBytePriorityQueue(target);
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
    public byte removeFirstByte() {
        throw new UnsupportedOperationException();
    }

    @Override
    public ByteComparator comparator() {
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
