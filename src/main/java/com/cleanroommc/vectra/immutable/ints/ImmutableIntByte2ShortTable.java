/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntByteShortConsumer;
import com.cleanroommc.vectra.api.function.IntByteToShortFunction;
import com.cleanroommc.vectra.api.table.ints.IntByte2ShortTable;
import com.cleanroommc.vectra.api.table.ints.IntByte2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntByte2ShortHashTable;

public final class ImmutableIntByte2ShortTable implements IntByte2ShortTable, Immutable {

    private static final IntByte2ShortTable EMPTY = new ImmutableIntByte2ShortTable(new IntByte2ShortHashTable());

    private final IntByte2ShortTable delegate;

    private ImmutableIntByte2ShortTable(IntByte2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static IntByte2ShortTable of() {
        return EMPTY;
    }

    public static IntByte2ShortTable copyOf(IntByte2ShortTable source) {
        if (source instanceof ImmutableIntByte2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntByte2ShortHashTable copy = new IntByte2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntByte2ShortTable(copy);
    }

    public static IntByte2ShortTable wrap(IntByte2ShortTable target) {
        if (target instanceof ImmutableIntByte2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntByte2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(int row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(int row, byte column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(int row, byte column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int row, byte column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int row, byte column, IntByteToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntByte2ShortTableCursor cursor() {
        IntByte2ShortTableCursor cursor = delegate.cursor();
        return new IntByte2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
