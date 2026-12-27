/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjByteConsumer;
import com.cleanroommc.vectra.api.function.IntObjToByteFunction;
import com.cleanroommc.vectra.api.table.ints.IntObj2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntObj2ByteHashTable;

public final class ImmutableIntObj2ByteTable<C> implements IntObj2ByteTable<C>, Immutable {

    private static final IntObj2ByteTable<?> EMPTY = new ImmutableIntObj2ByteTable<>(new IntObj2ByteHashTable<>());

    private final IntObj2ByteTable<C> delegate;

    private ImmutableIntObj2ByteTable(IntObj2ByteTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2ByteTable<C> of() {
        return (IntObj2ByteTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2ByteTable<C> copyOf(IntObj2ByteTable<C> source) {
        if (source instanceof ImmutableIntObj2ByteTable<?> immutable) {
            return (IntObj2ByteTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntObj2ByteHashTable<C> copy = new IntObj2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntObj2ByteTable<>(copy);
    }

    public static <C> IntObj2ByteTable<C> wrap(IntObj2ByteTable<C> target) {
        if (target instanceof ImmutableIntObj2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntObj2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(int row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(int row, C column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(int row, C column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int row, C column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int row, C column, IntObjToByteFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjByteConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public IntObj2ByteTableCursor<C> cursor() {
        IntObj2ByteTableCursor<C> cursor = delegate.cursor();
        return new IntObj2ByteTableCursor<>() {

            @Override
            public boolean hasNext() {
                return cursor.hasNext();
            }

            @Override
            public void next() {
                cursor.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }

            @Override
            public int row() {
                return cursor.row();
            }

            @Override
            public C column() {
                return cursor.column();
            }

            @Override
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
                throw new UnsupportedOperationException();
            }

        };
    }

    @Override
    public void clear() {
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
