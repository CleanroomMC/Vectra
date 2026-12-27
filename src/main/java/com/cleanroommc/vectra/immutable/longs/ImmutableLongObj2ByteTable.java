/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongObjByteConsumer;
import com.cleanroommc.vectra.api.function.LongObjToByteFunction;
import com.cleanroommc.vectra.api.table.longs.LongObj2ByteTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongObj2ByteHashTable;

public final class ImmutableLongObj2ByteTable<C> implements LongObj2ByteTable<C>, Immutable {

    private static final LongObj2ByteTable<?> EMPTY = new ImmutableLongObj2ByteTable<>(new LongObj2ByteHashTable<>());

    private final LongObj2ByteTable<C> delegate;

    private ImmutableLongObj2ByteTable(LongObj2ByteTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2ByteTable<C> of() {
        return (LongObj2ByteTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2ByteTable<C> copyOf(LongObj2ByteTable<C> source) {
        if (source instanceof ImmutableLongObj2ByteTable<?> immutable) {
            return (LongObj2ByteTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongObj2ByteHashTable<C> copy = new LongObj2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongObj2ByteTable<>(copy);
    }

    public static <C> LongObj2ByteTable<C> wrap(LongObj2ByteTable<C> target) {
        if (target instanceof ImmutableLongObj2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongObj2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(long row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(long row, C column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(long row, C column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long row, C column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long row, C column, LongObjToByteFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjByteConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public LongObj2ByteTableCursor<C> cursor() {
        LongObj2ByteTableCursor<C> cursor = delegate.cursor();
        return new LongObj2ByteTableCursor<>() {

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
            public long row() {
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
