/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoubleToShortFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2ShortTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2ShortHashTable;

public final class ImmutableDoubleDouble2ShortTable implements DoubleDouble2ShortTable, Immutable {

    private static final DoubleDouble2ShortTable EMPTY = new ImmutableDoubleDouble2ShortTable(new DoubleDouble2ShortHashTable());

    private final DoubleDouble2ShortTable delegate;

    private ImmutableDoubleDouble2ShortTable(DoubleDouble2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleDouble2ShortTable of() {
        return EMPTY;
    }

    public static DoubleDouble2ShortTable copyOf(DoubleDouble2ShortTable source) {
        if (source instanceof ImmutableDoubleDouble2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleDouble2ShortHashTable copy = new DoubleDouble2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleDouble2ShortTable(copy);
    }

    public static DoubleDouble2ShortTable wrap(DoubleDouble2ShortTable target) {
        if (target instanceof ImmutableDoubleDouble2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleDouble2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(double row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(double row, double column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(double row, double column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(double row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(double row, double column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(double row, double column, DoubleDoubleToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleDouble2ShortTableCursor cursor() {
        DoubleDouble2ShortTableCursor cursor = delegate.cursor();
        return new DoubleDouble2ShortTableCursor() {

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
