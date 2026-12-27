/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntDoubleToBooleanFunction;
import com.cleanroommc.vectra.api.table.ints.IntDouble2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntDouble2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntDouble2BooleanHashTable;

public final class ImmutableIntDouble2BooleanTable implements IntDouble2BooleanTable, Immutable {

    private static final IntDouble2BooleanTable EMPTY = new ImmutableIntDouble2BooleanTable(new IntDouble2BooleanHashTable());

    private final IntDouble2BooleanTable delegate;

    private ImmutableIntDouble2BooleanTable(IntDouble2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static IntDouble2BooleanTable of() {
        return EMPTY;
    }

    public static IntDouble2BooleanTable copyOf(IntDouble2BooleanTable source) {
        if (source instanceof ImmutableIntDouble2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntDouble2BooleanHashTable copy = new IntDouble2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntDouble2BooleanTable(copy);
    }

    public static IntDouble2BooleanTable wrap(IntDouble2BooleanTable target) {
        if (target instanceof ImmutableIntDouble2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntDouble2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(int row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(int row, double column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(int row, double column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(int row, double column, IntDoubleToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntDouble2BooleanTableCursor cursor() {
        IntDouble2BooleanTableCursor cursor = delegate.cursor();
        return new IntDouble2BooleanTableCursor() {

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
