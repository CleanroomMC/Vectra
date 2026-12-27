/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleCharBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharToBooleanFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2BooleanTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleChar2BooleanHashTable;

public final class ImmutableDoubleChar2BooleanTable implements DoubleChar2BooleanTable, Immutable {

    private static final DoubleChar2BooleanTable EMPTY = new ImmutableDoubleChar2BooleanTable(new DoubleChar2BooleanHashTable());

    private final DoubleChar2BooleanTable delegate;

    private ImmutableDoubleChar2BooleanTable(DoubleChar2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleChar2BooleanTable of() {
        return EMPTY;
    }

    public static DoubleChar2BooleanTable copyOf(DoubleChar2BooleanTable source) {
        if (source instanceof ImmutableDoubleChar2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleChar2BooleanHashTable copy = new DoubleChar2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleChar2BooleanTable(copy);
    }

    public static DoubleChar2BooleanTable wrap(DoubleChar2BooleanTable target) {
        if (target instanceof ImmutableDoubleChar2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleChar2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(double row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(double row, char column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(double row, char column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double row, char column, DoubleCharToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleChar2BooleanTableCursor cursor() {
        DoubleChar2BooleanTableCursor cursor = delegate.cursor();
        return new DoubleChar2BooleanTableCursor() {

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
            public char column() {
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
