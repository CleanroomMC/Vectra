/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntToBooleanFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2BooleanTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleInt2BooleanHashTable;

public final class ImmutableDoubleInt2BooleanTable implements DoubleInt2BooleanTable, Immutable {

    private static final DoubleInt2BooleanTable EMPTY = new ImmutableDoubleInt2BooleanTable(new DoubleInt2BooleanHashTable());

    private final DoubleInt2BooleanTable delegate;

    private ImmutableDoubleInt2BooleanTable(DoubleInt2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleInt2BooleanTable of() {
        return EMPTY;
    }

    public static DoubleInt2BooleanTable copyOf(DoubleInt2BooleanTable source) {
        if (source instanceof ImmutableDoubleInt2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleInt2BooleanHashTable copy = new DoubleInt2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleInt2BooleanTable(copy);
    }

    public static DoubleInt2BooleanTable wrap(DoubleInt2BooleanTable target) {
        if (target instanceof ImmutableDoubleInt2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleInt2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(double row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(double row, int column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(double row, int column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double row, int column, DoubleIntToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleInt2BooleanTableCursor cursor() {
        DoubleInt2BooleanTableCursor cursor = delegate.cursor();
        return new DoubleInt2BooleanTableCursor() {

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
