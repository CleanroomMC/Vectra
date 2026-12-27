/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntByteToBooleanFunction;
import com.cleanroommc.vectra.api.table.ints.IntByte2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntByte2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntByte2BooleanHashTable;

public final class ImmutableIntByte2BooleanTable implements IntByte2BooleanTable, Immutable {

    private static final IntByte2BooleanTable EMPTY = new ImmutableIntByte2BooleanTable(new IntByte2BooleanHashTable());

    private final IntByte2BooleanTable delegate;

    private ImmutableIntByte2BooleanTable(IntByte2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static IntByte2BooleanTable of() {
        return EMPTY;
    }

    public static IntByte2BooleanTable copyOf(IntByte2BooleanTable source) {
        if (source instanceof ImmutableIntByte2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntByte2BooleanHashTable copy = new IntByte2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntByte2BooleanTable(copy);
    }

    public static IntByte2BooleanTable wrap(IntByte2BooleanTable target) {
        if (target instanceof ImmutableIntByte2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntByte2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(int row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(int row, byte column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(int row, byte column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(int row, byte column, IntByteToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntByte2BooleanTableCursor cursor() {
        IntByte2BooleanTableCursor cursor = delegate.cursor();
        return new IntByte2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
