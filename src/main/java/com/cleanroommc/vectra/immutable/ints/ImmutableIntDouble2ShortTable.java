/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleShortConsumer;
import com.cleanroommc.vectra.api.function.IntDoubleToShortFunction;
import com.cleanroommc.vectra.api.table.ints.IntDouble2ShortTable;
import com.cleanroommc.vectra.api.table.ints.IntDouble2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntDouble2ShortHashTable;

public final class ImmutableIntDouble2ShortTable implements IntDouble2ShortTable, Immutable {

    private static final IntDouble2ShortTable EMPTY = new ImmutableIntDouble2ShortTable(new IntDouble2ShortHashTable());

    private final IntDouble2ShortTable delegate;

    private ImmutableIntDouble2ShortTable(IntDouble2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static IntDouble2ShortTable of() {
        return EMPTY;
    }

    public static IntDouble2ShortTable copyOf(IntDouble2ShortTable source) {
        if (source instanceof ImmutableIntDouble2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntDouble2ShortHashTable copy = new IntDouble2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntDouble2ShortTable(copy);
    }

    public static IntDouble2ShortTable wrap(IntDouble2ShortTable target) {
        if (target instanceof ImmutableIntDouble2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntDouble2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(int row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(int row, double column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(int row, double column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int row, double column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int row, double column, IntDoubleToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntDouble2ShortTableCursor cursor() {
        IntDouble2ShortTableCursor cursor = delegate.cursor();
        return new IntDouble2ShortTableCursor() {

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
