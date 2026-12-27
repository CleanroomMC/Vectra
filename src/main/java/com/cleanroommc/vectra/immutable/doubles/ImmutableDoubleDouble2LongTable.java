/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoubleToLongFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2LongTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2LongHashTable;

public final class ImmutableDoubleDouble2LongTable implements DoubleDouble2LongTable, Immutable {

    private static final DoubleDouble2LongTable EMPTY = new ImmutableDoubleDouble2LongTable(new DoubleDouble2LongHashTable());

    private final DoubleDouble2LongTable delegate;

    private ImmutableDoubleDouble2LongTable(DoubleDouble2LongTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleDouble2LongTable of() {
        return EMPTY;
    }

    public static DoubleDouble2LongTable copyOf(DoubleDouble2LongTable source) {
        if (source instanceof ImmutableDoubleDouble2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleDouble2LongHashTable copy = new DoubleDouble2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleDouble2LongTable(copy);
    }

    public static DoubleDouble2LongTable wrap(DoubleDouble2LongTable target) {
        if (target instanceof ImmutableDoubleDouble2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleDouble2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(double row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(double row, double column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(double row, double column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(double row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(double row, double column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(double row, double column, DoubleDoubleToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleDouble2LongTableCursor cursor() {
        DoubleDouble2LongTableCursor cursor = delegate.cursor();
        return new DoubleDouble2LongTableCursor() {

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
