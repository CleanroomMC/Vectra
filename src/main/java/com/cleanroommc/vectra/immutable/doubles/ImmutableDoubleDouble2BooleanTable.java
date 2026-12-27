/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoubleToBooleanFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2BooleanTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2BooleanHashTable;

public final class ImmutableDoubleDouble2BooleanTable implements DoubleDouble2BooleanTable, Immutable {

    private static final DoubleDouble2BooleanTable EMPTY = new ImmutableDoubleDouble2BooleanTable(new DoubleDouble2BooleanHashTable());

    private final DoubleDouble2BooleanTable delegate;

    private ImmutableDoubleDouble2BooleanTable(DoubleDouble2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleDouble2BooleanTable of() {
        return EMPTY;
    }

    public static DoubleDouble2BooleanTable copyOf(DoubleDouble2BooleanTable source) {
        if (source instanceof ImmutableDoubleDouble2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleDouble2BooleanHashTable copy = new DoubleDouble2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleDouble2BooleanTable(copy);
    }

    public static DoubleDouble2BooleanTable wrap(DoubleDouble2BooleanTable target) {
        if (target instanceof ImmutableDoubleDouble2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleDouble2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(double row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(double row, double column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(double row, double column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double row, double column, DoubleDoubleToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleDouble2BooleanTableCursor cursor() {
        DoubleDouble2BooleanTableCursor cursor = delegate.cursor();
        return new DoubleDouble2BooleanTableCursor() {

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
