/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongIntByteConsumer;
import com.cleanroommc.vectra.api.function.LongIntToByteFunction;
import com.cleanroommc.vectra.api.table.longs.LongInt2ByteTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongInt2ByteHashTable;

public final class ImmutableLongInt2ByteTable implements LongInt2ByteTable, Immutable {

    private static final LongInt2ByteTable EMPTY = new ImmutableLongInt2ByteTable(new LongInt2ByteHashTable());

    private final LongInt2ByteTable delegate;

    private ImmutableLongInt2ByteTable(LongInt2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static LongInt2ByteTable of() {
        return EMPTY;
    }

    public static LongInt2ByteTable copyOf(LongInt2ByteTable source) {
        if (source instanceof ImmutableLongInt2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongInt2ByteHashTable copy = new LongInt2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongInt2ByteTable(copy);
    }

    public static LongInt2ByteTable wrap(LongInt2ByteTable target) {
        if (target instanceof ImmutableLongInt2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongInt2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(long row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(long row, int column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(long row, int column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long row, int column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long row, int column, LongIntToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongInt2ByteTableCursor cursor() {
        LongInt2ByteTableCursor cursor = delegate.cursor();
        return new LongInt2ByteTableCursor() {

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
            public int column() {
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
