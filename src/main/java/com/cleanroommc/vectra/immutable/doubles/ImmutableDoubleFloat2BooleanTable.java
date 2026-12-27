/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatToBooleanFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2BooleanTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleFloat2BooleanHashTable;

public final class ImmutableDoubleFloat2BooleanTable implements DoubleFloat2BooleanTable, Immutable {

    private static final DoubleFloat2BooleanTable EMPTY = new ImmutableDoubleFloat2BooleanTable(new DoubleFloat2BooleanHashTable());

    private final DoubleFloat2BooleanTable delegate;

    private ImmutableDoubleFloat2BooleanTable(DoubleFloat2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleFloat2BooleanTable of() {
        return EMPTY;
    }

    public static DoubleFloat2BooleanTable copyOf(DoubleFloat2BooleanTable source) {
        if (source instanceof ImmutableDoubleFloat2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleFloat2BooleanHashTable copy = new DoubleFloat2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleFloat2BooleanTable(copy);
    }

    public static DoubleFloat2BooleanTable wrap(DoubleFloat2BooleanTable target) {
        if (target instanceof ImmutableDoubleFloat2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleFloat2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(double row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(double row, float column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(double row, float column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double row, float column, DoubleFloatToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleFloat2BooleanTableCursor cursor() {
        DoubleFloat2BooleanTableCursor cursor = delegate.cursor();
        return new DoubleFloat2BooleanTableCursor() {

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
