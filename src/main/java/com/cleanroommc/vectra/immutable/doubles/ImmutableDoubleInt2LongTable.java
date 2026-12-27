/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntToLongFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2LongTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleInt2LongHashTable;

public final class ImmutableDoubleInt2LongTable implements DoubleInt2LongTable, Immutable {

    private static final DoubleInt2LongTable EMPTY = new ImmutableDoubleInt2LongTable(new DoubleInt2LongHashTable());

    private final DoubleInt2LongTable delegate;

    private ImmutableDoubleInt2LongTable(DoubleInt2LongTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleInt2LongTable of() {
        return EMPTY;
    }

    public static DoubleInt2LongTable copyOf(DoubleInt2LongTable source) {
        if (source instanceof ImmutableDoubleInt2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleInt2LongHashTable copy = new DoubleInt2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleInt2LongTable(copy);
    }

    public static DoubleInt2LongTable wrap(DoubleInt2LongTable target) {
        if (target instanceof ImmutableDoubleInt2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleInt2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(double row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(double row, int column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(double row, int column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(double row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(double row, int column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(double row, int column, DoubleIntToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleInt2LongTableCursor cursor() {
        DoubleInt2LongTableCursor cursor = delegate.cursor();
        return new DoubleInt2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
