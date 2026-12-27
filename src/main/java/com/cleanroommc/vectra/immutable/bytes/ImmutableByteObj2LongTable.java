/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteObjLongConsumer;
import com.cleanroommc.vectra.api.function.ByteObjToLongFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2LongTable;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteObj2LongHashTable;

public final class ImmutableByteObj2LongTable<C> implements ByteObj2LongTable<C>, Immutable {

    private static final ByteObj2LongTable<?> EMPTY = new ImmutableByteObj2LongTable<>(new ByteObj2LongHashTable<>());

    private final ByteObj2LongTable<C> delegate;

    private ImmutableByteObj2LongTable(ByteObj2LongTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2LongTable<C> of() {
        return (ByteObj2LongTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2LongTable<C> copyOf(ByteObj2LongTable<C> source) {
        if (source instanceof ImmutableByteObj2LongTable<?> immutable) {
            return (ByteObj2LongTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteObj2LongHashTable<C> copy = new ByteObj2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteObj2LongTable<>(copy);
    }

    public static <C> ByteObj2LongTable<C> wrap(ByteObj2LongTable<C> target) {
        if (target instanceof ImmutableByteObj2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteObj2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(byte row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(byte row, C column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(byte row, C column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(byte row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(byte row, C column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(byte row, C column, ByteObjToLongFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjLongConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteObj2LongTableCursor<C> cursor() {
        ByteObj2LongTableCursor<C> cursor = delegate.cursor();
        return new ByteObj2LongTableCursor<>() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
