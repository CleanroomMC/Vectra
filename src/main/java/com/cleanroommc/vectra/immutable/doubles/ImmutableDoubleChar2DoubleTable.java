/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleCharDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharToDoubleFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2DoubleTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleChar2DoubleHashTable;

public final class ImmutableDoubleChar2DoubleTable implements DoubleChar2DoubleTable, Immutable {

    private static final DoubleChar2DoubleTable EMPTY = new ImmutableDoubleChar2DoubleTable(new DoubleChar2DoubleHashTable());

    private final DoubleChar2DoubleTable delegate;

    private ImmutableDoubleChar2DoubleTable(DoubleChar2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleChar2DoubleTable of() {
        return EMPTY;
    }

    public static DoubleChar2DoubleTable copyOf(DoubleChar2DoubleTable source) {
        if (source instanceof ImmutableDoubleChar2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleChar2DoubleHashTable copy = new DoubleChar2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleChar2DoubleTable(copy);
    }

    public static DoubleChar2DoubleTable wrap(DoubleChar2DoubleTable target) {
        if (target instanceof ImmutableDoubleChar2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleChar2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(double row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(double row, char column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(double row, char column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double row, char column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double row, char column, DoubleCharToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleChar2DoubleTableCursor cursor() {
        DoubleChar2DoubleTableCursor cursor = delegate.cursor();
        return new DoubleChar2DoubleTableCursor() {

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
