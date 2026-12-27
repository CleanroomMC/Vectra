/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntShortByteConsumer;
import com.cleanroommc.vectra.api.function.IntShortToByteFunction;
import com.cleanroommc.vectra.api.table.ints.IntShort2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntShort2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntShort2ByteHashTable;

public final class ImmutableIntShort2ByteTable implements IntShort2ByteTable, Immutable {

    private static final IntShort2ByteTable EMPTY = new ImmutableIntShort2ByteTable(new IntShort2ByteHashTable());

    private final IntShort2ByteTable delegate;

    private ImmutableIntShort2ByteTable(IntShort2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static IntShort2ByteTable of() {
        return EMPTY;
    }

    public static IntShort2ByteTable copyOf(IntShort2ByteTable source) {
        if (source instanceof ImmutableIntShort2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntShort2ByteHashTable copy = new IntShort2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntShort2ByteTable(copy);
    }

    public static IntShort2ByteTable wrap(IntShort2ByteTable target) {
        if (target instanceof ImmutableIntShort2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntShort2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(int row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(int row, short column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(int row, short column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int row, short column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int row, short column, IntShortToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntShort2ByteTableCursor cursor() {
        IntShort2ByteTableCursor cursor = delegate.cursor();
        return new IntShort2ByteTableCursor() {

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
            public short column() {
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
