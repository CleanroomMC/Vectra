/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntByteLongConsumer;
import com.cleanroommc.vectra.api.function.IntByteToLongFunction;
import com.cleanroommc.vectra.api.table.ints.IntByte2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntByte2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntByte2LongHashTable;

public final class ImmutableIntByte2LongTable implements IntByte2LongTable, Immutable {

    private static final IntByte2LongTable EMPTY = new ImmutableIntByte2LongTable(new IntByte2LongHashTable());

    private final IntByte2LongTable delegate;

    private ImmutableIntByte2LongTable(IntByte2LongTable delegate) {
        this.delegate = delegate;
    }

    public static IntByte2LongTable of() {
        return EMPTY;
    }

    public static IntByte2LongTable copyOf(IntByte2LongTable source) {
        if (source instanceof ImmutableIntByte2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntByte2LongHashTable copy = new IntByte2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntByte2LongTable(copy);
    }

    public static IntByte2LongTable wrap(IntByte2LongTable target) {
        if (target instanceof ImmutableIntByte2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntByte2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(int row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(int row, byte column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(int row, byte column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int row, byte column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int row, byte column, IntByteToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntByte2LongTableCursor cursor() {
        IntByte2LongTableCursor cursor = delegate.cursor();
        return new IntByte2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
