/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteObjByteConsumer;
import com.cleanroommc.vectra.api.function.ByteObjToByteFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2ByteTable;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteObj2ByteHashTable;

public final class ImmutableByteObj2ByteTable<C> implements ByteObj2ByteTable<C>, Immutable {

    private static final ByteObj2ByteTable<?> EMPTY = new ImmutableByteObj2ByteTable<>(new ByteObj2ByteHashTable<>());

    private final ByteObj2ByteTable<C> delegate;

    private ImmutableByteObj2ByteTable(ByteObj2ByteTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2ByteTable<C> of() {
        return (ByteObj2ByteTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2ByteTable<C> copyOf(ByteObj2ByteTable<C> source) {
        if (source instanceof ImmutableByteObj2ByteTable<?> immutable) {
            return (ByteObj2ByteTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteObj2ByteHashTable<C> copy = new ByteObj2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteObj2ByteTable<>(copy);
    }

    public static <C> ByteObj2ByteTable<C> wrap(ByteObj2ByteTable<C> target) {
        if (target instanceof ImmutableByteObj2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteObj2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(byte row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(byte row, C column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(byte row, C column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte row, C column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte row, C column, ByteObjToByteFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjByteConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteObj2ByteTableCursor<C> cursor() {
        ByteObj2ByteTableCursor<C> cursor = delegate.cursor();
        return new ByteObj2ByteTableCursor<>() {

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
            public byte row() {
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
