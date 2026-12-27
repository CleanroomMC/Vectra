/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntFloatByteConsumer;
import com.cleanroommc.vectra.api.function.IntFloatToByteFunction;
import com.cleanroommc.vectra.api.table.ints.IntFloat2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntFloat2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntFloat2ByteHashTable;

public final class ImmutableIntFloat2ByteTable implements IntFloat2ByteTable, Immutable {

    private static final IntFloat2ByteTable EMPTY = new ImmutableIntFloat2ByteTable(new IntFloat2ByteHashTable());

    private final IntFloat2ByteTable delegate;

    private ImmutableIntFloat2ByteTable(IntFloat2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static IntFloat2ByteTable of() {
        return EMPTY;
    }

    public static IntFloat2ByteTable copyOf(IntFloat2ByteTable source) {
        if (source instanceof ImmutableIntFloat2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntFloat2ByteHashTable copy = new IntFloat2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntFloat2ByteTable(copy);
    }

    public static IntFloat2ByteTable wrap(IntFloat2ByteTable target) {
        if (target instanceof ImmutableIntFloat2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntFloat2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(int row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(int row, float column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(int row, float column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int row, float column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int row, float column, IntFloatToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntFloat2ByteTableCursor cursor() {
        IntFloat2ByteTableCursor cursor = delegate.cursor();
        return new IntFloat2ByteTableCursor() {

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
            public float column() {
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
