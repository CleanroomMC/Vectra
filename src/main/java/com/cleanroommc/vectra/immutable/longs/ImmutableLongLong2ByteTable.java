/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongLongByteConsumer;
import com.cleanroommc.vectra.api.function.LongLongToByteFunction;
import com.cleanroommc.vectra.api.table.longs.LongLong2ByteTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongLong2ByteHashTable;

public final class ImmutableLongLong2ByteTable implements LongLong2ByteTable, Immutable {

    private static final LongLong2ByteTable EMPTY = new ImmutableLongLong2ByteTable(new LongLong2ByteHashTable());

    private final LongLong2ByteTable delegate;

    private ImmutableLongLong2ByteTable(LongLong2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static LongLong2ByteTable of() {
        return EMPTY;
    }

    public static LongLong2ByteTable copyOf(LongLong2ByteTable source) {
        if (source instanceof ImmutableLongLong2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongLong2ByteHashTable copy = new LongLong2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongLong2ByteTable(copy);
    }

    public static LongLong2ByteTable wrap(LongLong2ByteTable target) {
        if (target instanceof ImmutableLongLong2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongLong2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(long row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(long row, long column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(long row, long column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long row, long column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long row, long column, LongLongToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongLong2ByteTableCursor cursor() {
        LongLong2ByteTableCursor cursor = delegate.cursor();
        return new LongLong2ByteTableCursor() {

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
            public long column() {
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
