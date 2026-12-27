/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleByteConsumer;
import com.cleanroommc.vectra.api.function.IntDoubleToByteFunction;
import com.cleanroommc.vectra.api.table.ints.IntDouble2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntDouble2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntDouble2ByteHashTable;

public final class ImmutableIntDouble2ByteTable implements IntDouble2ByteTable, Immutable {

    private static final IntDouble2ByteTable EMPTY = new ImmutableIntDouble2ByteTable(new IntDouble2ByteHashTable());

    private final IntDouble2ByteTable delegate;

    private ImmutableIntDouble2ByteTable(IntDouble2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static IntDouble2ByteTable of() {
        return EMPTY;
    }

    public static IntDouble2ByteTable copyOf(IntDouble2ByteTable source) {
        if (source instanceof ImmutableIntDouble2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntDouble2ByteHashTable copy = new IntDouble2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntDouble2ByteTable(copy);
    }

    public static IntDouble2ByteTable wrap(IntDouble2ByteTable target) {
        if (target instanceof ImmutableIntDouble2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntDouble2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(int row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(int row, double column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(int row, double column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int row, double column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int row, double column, IntDoubleToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntDouble2ByteTableCursor cursor() {
        IntDouble2ByteTableCursor cursor = delegate.cursor();
        return new IntDouble2ByteTableCursor() {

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
            public double column() {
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
