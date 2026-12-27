/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteObjShortConsumer;
import com.cleanroommc.vectra.api.function.ByteObjToShortFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2ShortTable;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteObj2ShortHashTable;

public final class ImmutableByteObj2ShortTable<C> implements ByteObj2ShortTable<C>, Immutable {

    private static final ByteObj2ShortTable<?> EMPTY = new ImmutableByteObj2ShortTable<>(new ByteObj2ShortHashTable<>());

    private final ByteObj2ShortTable<C> delegate;

    private ImmutableByteObj2ShortTable(ByteObj2ShortTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2ShortTable<C> of() {
        return (ByteObj2ShortTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2ShortTable<C> copyOf(ByteObj2ShortTable<C> source) {
        if (source instanceof ImmutableByteObj2ShortTable<?> immutable) {
            return (ByteObj2ShortTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteObj2ShortHashTable<C> copy = new ByteObj2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteObj2ShortTable<>(copy);
    }

    public static <C> ByteObj2ShortTable<C> wrap(ByteObj2ShortTable<C> target) {
        if (target instanceof ImmutableByteObj2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteObj2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(byte row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(byte row, C column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(byte row, C column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte row, C column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte row, C column, ByteObjToShortFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjShortConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteObj2ShortTableCursor<C> cursor() {
        ByteObj2ShortTableCursor<C> cursor = delegate.cursor();
        return new ByteObj2ShortTableCursor<>() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
