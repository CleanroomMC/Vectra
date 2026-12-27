/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongShortConsumer;
import com.cleanroommc.vectra.api.function.IntLongToShortFunction;
import com.cleanroommc.vectra.api.table.ints.IntLong2ShortTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntLong2ShortHashTable;

public final class ImmutableIntLong2ShortTable implements IntLong2ShortTable, Immutable {

    private static final IntLong2ShortTable EMPTY = new ImmutableIntLong2ShortTable(new IntLong2ShortHashTable());

    private final IntLong2ShortTable delegate;

    private ImmutableIntLong2ShortTable(IntLong2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static IntLong2ShortTable of() {
        return EMPTY;
    }

    public static IntLong2ShortTable copyOf(IntLong2ShortTable source) {
        if (source instanceof ImmutableIntLong2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntLong2ShortHashTable copy = new IntLong2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntLong2ShortTable(copy);
    }

    public static IntLong2ShortTable wrap(IntLong2ShortTable target) {
        if (target instanceof ImmutableIntLong2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntLong2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(int row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(int row, long column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(int row, long column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int row, long column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int row, long column, IntLongToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntLong2ShortTableCursor cursor() {
        IntLong2ShortTableCursor cursor = delegate.cursor();
        return new IntLong2ShortTableCursor() {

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
