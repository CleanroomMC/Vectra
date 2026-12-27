/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2DoubleTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleInt2DoubleHashTable;

public final class ImmutableDoubleInt2DoubleTable implements DoubleInt2DoubleTable, Immutable {

    private static final DoubleInt2DoubleTable EMPTY = new ImmutableDoubleInt2DoubleTable(new DoubleInt2DoubleHashTable());

    private final DoubleInt2DoubleTable delegate;

    private ImmutableDoubleInt2DoubleTable(DoubleInt2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleInt2DoubleTable of() {
        return EMPTY;
    }

    public static DoubleInt2DoubleTable copyOf(DoubleInt2DoubleTable source) {
        if (source instanceof ImmutableDoubleInt2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleInt2DoubleHashTable copy = new DoubleInt2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleInt2DoubleTable(copy);
    }

    public static DoubleInt2DoubleTable wrap(DoubleInt2DoubleTable target) {
        if (target instanceof ImmutableDoubleInt2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleInt2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(double row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(double row, int column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(double row, int column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double row, int column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double row, int column, DoubleIntToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleInt2DoubleTableCursor cursor() {
        DoubleInt2DoubleTableCursor cursor = delegate.cursor();
        return new DoubleInt2DoubleTableCursor() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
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
