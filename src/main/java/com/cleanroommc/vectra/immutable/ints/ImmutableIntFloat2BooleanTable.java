/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntFloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntFloatToBooleanFunction;
import com.cleanroommc.vectra.api.table.ints.IntFloat2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntFloat2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntFloat2BooleanHashTable;

public final class ImmutableIntFloat2BooleanTable implements IntFloat2BooleanTable, Immutable {

    private static final IntFloat2BooleanTable EMPTY = new ImmutableIntFloat2BooleanTable(new IntFloat2BooleanHashTable());

    private final IntFloat2BooleanTable delegate;

    private ImmutableIntFloat2BooleanTable(IntFloat2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static IntFloat2BooleanTable of() {
        return EMPTY;
    }

    public static IntFloat2BooleanTable copyOf(IntFloat2BooleanTable source) {
        if (source instanceof ImmutableIntFloat2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntFloat2BooleanHashTable copy = new IntFloat2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntFloat2BooleanTable(copy);
    }

    public static IntFloat2BooleanTable wrap(IntFloat2BooleanTable target) {
        if (target instanceof ImmutableIntFloat2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntFloat2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(int row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(int row, float column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(int row, float column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(int row, float column, IntFloatToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntFloat2BooleanTableCursor cursor() {
        IntFloat2BooleanTableCursor cursor = delegate.cursor();
        return new IntFloat2BooleanTableCursor() {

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
