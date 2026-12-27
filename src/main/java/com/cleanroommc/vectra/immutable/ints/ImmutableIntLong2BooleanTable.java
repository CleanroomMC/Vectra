/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntLongToBooleanFunction;
import com.cleanroommc.vectra.api.table.ints.IntLong2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntLong2BooleanHashTable;

public final class ImmutableIntLong2BooleanTable implements IntLong2BooleanTable, Immutable {

    private static final IntLong2BooleanTable EMPTY = new ImmutableIntLong2BooleanTable(new IntLong2BooleanHashTable());

    private final IntLong2BooleanTable delegate;

    private ImmutableIntLong2BooleanTable(IntLong2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static IntLong2BooleanTable of() {
        return EMPTY;
    }

    public static IntLong2BooleanTable copyOf(IntLong2BooleanTable source) {
        if (source instanceof ImmutableIntLong2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntLong2BooleanHashTable copy = new IntLong2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntLong2BooleanTable(copy);
    }

    public static IntLong2BooleanTable wrap(IntLong2BooleanTable target) {
        if (target instanceof ImmutableIntLong2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntLong2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(int row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(int row, long column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(int row, long column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(int row, long column, IntLongToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntLong2BooleanTableCursor cursor() {
        IntLong2BooleanTableCursor cursor = delegate.cursor();
        return new IntLong2BooleanTableCursor() {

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
            public long column() {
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
