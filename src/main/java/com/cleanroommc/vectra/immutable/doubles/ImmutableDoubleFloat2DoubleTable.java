/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatToDoubleFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2DoubleTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleFloat2DoubleHashTable;

public final class ImmutableDoubleFloat2DoubleTable implements DoubleFloat2DoubleTable, Immutable {

    private static final DoubleFloat2DoubleTable EMPTY = new ImmutableDoubleFloat2DoubleTable(new DoubleFloat2DoubleHashTable());

    private final DoubleFloat2DoubleTable delegate;

    private ImmutableDoubleFloat2DoubleTable(DoubleFloat2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleFloat2DoubleTable of() {
        return EMPTY;
    }

    public static DoubleFloat2DoubleTable copyOf(DoubleFloat2DoubleTable source) {
        if (source instanceof ImmutableDoubleFloat2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleFloat2DoubleHashTable copy = new DoubleFloat2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleFloat2DoubleTable(copy);
    }

    public static DoubleFloat2DoubleTable wrap(DoubleFloat2DoubleTable target) {
        if (target instanceof ImmutableDoubleFloat2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleFloat2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(double row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(double row, float column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(double row, float column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double row, float column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double row, float column, DoubleFloatToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleFloat2DoubleTableCursor cursor() {
        DoubleFloat2DoubleTableCursor cursor = delegate.cursor();
        return new DoubleFloat2DoubleTableCursor() {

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
