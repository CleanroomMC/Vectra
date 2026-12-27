/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongByteToBooleanFunction;
import com.cleanroommc.vectra.api.table.longs.LongByte2BooleanTable;
import com.cleanroommc.vectra.api.table.longs.LongByte2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongByte2BooleanHashTable;

public final class ImmutableLongByte2BooleanTable implements LongByte2BooleanTable, Immutable {

    private static final LongByte2BooleanTable EMPTY = new ImmutableLongByte2BooleanTable(new LongByte2BooleanHashTable());

    private final LongByte2BooleanTable delegate;

    private ImmutableLongByte2BooleanTable(LongByte2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static LongByte2BooleanTable of() {
        return EMPTY;
    }

    public static LongByte2BooleanTable copyOf(LongByte2BooleanTable source) {
        if (source instanceof ImmutableLongByte2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongByte2BooleanHashTable copy = new LongByte2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongByte2BooleanTable(copy);
    }

    public static LongByte2BooleanTable wrap(LongByte2BooleanTable target) {
        if (target instanceof ImmutableLongByte2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongByte2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(long row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(long row, byte column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(long row, byte column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(long row, byte column, LongByteToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongByte2BooleanTableCursor cursor() {
        LongByte2BooleanTableCursor cursor = delegate.cursor();
        return new LongByte2BooleanTableCursor() {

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
