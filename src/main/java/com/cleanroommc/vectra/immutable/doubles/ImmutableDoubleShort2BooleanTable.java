/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortToBooleanFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2BooleanTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleShort2BooleanHashTable;

public final class ImmutableDoubleShort2BooleanTable implements DoubleShort2BooleanTable, Immutable {

    private static final DoubleShort2BooleanTable EMPTY = new ImmutableDoubleShort2BooleanTable(new DoubleShort2BooleanHashTable());

    private final DoubleShort2BooleanTable delegate;

    private ImmutableDoubleShort2BooleanTable(DoubleShort2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleShort2BooleanTable of() {
        return EMPTY;
    }

    public static DoubleShort2BooleanTable copyOf(DoubleShort2BooleanTable source) {
        if (source instanceof ImmutableDoubleShort2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleShort2BooleanHashTable copy = new DoubleShort2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleShort2BooleanTable(copy);
    }

    public static DoubleShort2BooleanTable wrap(DoubleShort2BooleanTable target) {
        if (target instanceof ImmutableDoubleShort2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleShort2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(double row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(double row, short column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(double row, short column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double row, short column, DoubleShortToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleShort2BooleanTableCursor cursor() {
        DoubleShort2BooleanTableCursor cursor = delegate.cursor();
        return new DoubleShort2BooleanTableCursor() {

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
