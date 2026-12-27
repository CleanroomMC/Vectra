/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntToShortFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2ShortTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleInt2ShortHashTable;

public final class ImmutableDoubleInt2ShortTable implements DoubleInt2ShortTable, Immutable {

    private static final DoubleInt2ShortTable EMPTY = new ImmutableDoubleInt2ShortTable(new DoubleInt2ShortHashTable());

    private final DoubleInt2ShortTable delegate;

    private ImmutableDoubleInt2ShortTable(DoubleInt2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleInt2ShortTable of() {
        return EMPTY;
    }

    public static DoubleInt2ShortTable copyOf(DoubleInt2ShortTable source) {
        if (source instanceof ImmutableDoubleInt2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleInt2ShortHashTable copy = new DoubleInt2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleInt2ShortTable(copy);
    }

    public static DoubleInt2ShortTable wrap(DoubleInt2ShortTable target) {
        if (target instanceof ImmutableDoubleInt2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleInt2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(double row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(double row, int column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(double row, int column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(double row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(double row, int column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(double row, int column, DoubleIntToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleInt2ShortTableCursor cursor() {
        DoubleInt2ShortTableCursor cursor = delegate.cursor();
        return new DoubleInt2ShortTableCursor() {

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
            public double row() {
                return cursor.row();
            }

            @Override
            public int column() {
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
