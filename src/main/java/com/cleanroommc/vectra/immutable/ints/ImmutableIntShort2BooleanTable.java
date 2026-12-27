/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntShortToBooleanFunction;
import com.cleanroommc.vectra.api.table.ints.IntShort2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntShort2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntShort2BooleanHashTable;

public final class ImmutableIntShort2BooleanTable implements IntShort2BooleanTable, Immutable {

    private static final IntShort2BooleanTable EMPTY = new ImmutableIntShort2BooleanTable(new IntShort2BooleanHashTable());

    private final IntShort2BooleanTable delegate;

    private ImmutableIntShort2BooleanTable(IntShort2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static IntShort2BooleanTable of() {
        return EMPTY;
    }

    public static IntShort2BooleanTable copyOf(IntShort2BooleanTable source) {
        if (source instanceof ImmutableIntShort2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntShort2BooleanHashTable copy = new IntShort2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntShort2BooleanTable(copy);
    }

    public static IntShort2BooleanTable wrap(IntShort2BooleanTable target) {
        if (target instanceof ImmutableIntShort2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntShort2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(int row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(int row, short column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(int row, short column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(int row, short column, IntShortToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntShort2BooleanTableCursor cursor() {
        IntShort2BooleanTableCursor cursor = delegate.cursor();
        return new IntShort2BooleanTableCursor() {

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
