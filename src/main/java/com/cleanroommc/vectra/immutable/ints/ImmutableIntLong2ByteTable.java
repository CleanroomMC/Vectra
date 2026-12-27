/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongByteConsumer;
import com.cleanroommc.vectra.api.function.IntLongToByteFunction;
import com.cleanroommc.vectra.api.table.ints.IntLong2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntLong2ByteHashTable;

public final class ImmutableIntLong2ByteTable implements IntLong2ByteTable, Immutable {

    private static final IntLong2ByteTable EMPTY = new ImmutableIntLong2ByteTable(new IntLong2ByteHashTable());

    private final IntLong2ByteTable delegate;

    private ImmutableIntLong2ByteTable(IntLong2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static IntLong2ByteTable of() {
        return EMPTY;
    }

    public static IntLong2ByteTable copyOf(IntLong2ByteTable source) {
        if (source instanceof ImmutableIntLong2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntLong2ByteHashTable copy = new IntLong2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntLong2ByteTable(copy);
    }

    public static IntLong2ByteTable wrap(IntLong2ByteTable target) {
        if (target instanceof ImmutableIntLong2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntLong2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(int row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(int row, long column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(int row, long column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int row, long column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int row, long column, IntLongToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntLong2ByteTableCursor cursor() {
        IntLong2ByteTableCursor cursor = delegate.cursor();
        return new IntLong2ByteTableCursor() {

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
