/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongByteByteConsumer;
import com.cleanroommc.vectra.api.function.LongByteToByteFunction;
import com.cleanroommc.vectra.api.table.longs.LongByte2ByteTable;
import com.cleanroommc.vectra.api.table.longs.LongByte2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongByte2ByteHashTable;

public final class ImmutableLongByte2ByteTable implements LongByte2ByteTable, Immutable {

    private static final LongByte2ByteTable EMPTY = new ImmutableLongByte2ByteTable(new LongByte2ByteHashTable());

    private final LongByte2ByteTable delegate;

    private ImmutableLongByte2ByteTable(LongByte2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static LongByte2ByteTable of() {
        return EMPTY;
    }

    public static LongByte2ByteTable copyOf(LongByte2ByteTable source) {
        if (source instanceof ImmutableLongByte2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongByte2ByteHashTable copy = new LongByte2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongByte2ByteTable(copy);
    }

    public static LongByte2ByteTable wrap(LongByte2ByteTable target) {
        if (target instanceof ImmutableLongByte2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongByte2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(long row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(long row, byte column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(long row, byte column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long row, byte column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long row, byte column, LongByteToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongByte2ByteTableCursor cursor() {
        LongByte2ByteTableCursor cursor = delegate.cursor();
        return new LongByte2ByteTableCursor() {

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
            public byte column() {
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
