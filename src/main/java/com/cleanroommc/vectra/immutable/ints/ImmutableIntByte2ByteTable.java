/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntByteByteConsumer;
import com.cleanroommc.vectra.api.function.IntByteToByteFunction;
import com.cleanroommc.vectra.api.table.ints.IntByte2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntByte2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntByte2ByteHashTable;

public final class ImmutableIntByte2ByteTable implements IntByte2ByteTable, Immutable {

    private static final IntByte2ByteTable EMPTY = new ImmutableIntByte2ByteTable(new IntByte2ByteHashTable());

    private final IntByte2ByteTable delegate;

    private ImmutableIntByte2ByteTable(IntByte2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static IntByte2ByteTable of() {
        return EMPTY;
    }

    public static IntByte2ByteTable copyOf(IntByte2ByteTable source) {
        if (source instanceof ImmutableIntByte2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntByte2ByteHashTable copy = new IntByte2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntByte2ByteTable(copy);
    }

    public static IntByte2ByteTable wrap(IntByte2ByteTable target) {
        if (target instanceof ImmutableIntByte2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntByte2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(int row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(int row, byte column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(int row, byte column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int row, byte column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int row, byte column, IntByteToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntByte2ByteTableCursor cursor() {
        IntByte2ByteTableCursor cursor = delegate.cursor();
        return new IntByte2ByteTableCursor() {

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
