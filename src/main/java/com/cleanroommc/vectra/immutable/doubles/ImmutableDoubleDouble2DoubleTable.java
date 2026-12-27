/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleDoubleConsumer;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2DoubleTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2DoubleHashTable;

import java.util.function.DoubleBinaryOperator;

public final class ImmutableDoubleDouble2DoubleTable implements DoubleDouble2DoubleTable, Immutable {

    private static final DoubleDouble2DoubleTable EMPTY = new ImmutableDoubleDouble2DoubleTable(new DoubleDouble2DoubleHashTable());

    private final DoubleDouble2DoubleTable delegate;

    private ImmutableDoubleDouble2DoubleTable(DoubleDouble2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleDouble2DoubleTable of() {
        return EMPTY;
    }

    public static DoubleDouble2DoubleTable copyOf(DoubleDouble2DoubleTable source) {
        if (source instanceof ImmutableDoubleDouble2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleDouble2DoubleHashTable copy = new DoubleDouble2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleDouble2DoubleTable(copy);
    }

    public static DoubleDouble2DoubleTable wrap(DoubleDouble2DoubleTable target) {
        if (target instanceof ImmutableDoubleDouble2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleDouble2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(double row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(double row, double column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(double row, double column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double row, double column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double row, double column, DoubleBinaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleDouble2DoubleTableCursor cursor() {
        DoubleDouble2DoubleTableCursor cursor = delegate.cursor();
        return new DoubleDouble2DoubleTableCursor() {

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
