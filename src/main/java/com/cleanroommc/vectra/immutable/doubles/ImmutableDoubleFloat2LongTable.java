/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatToLongFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2LongTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleFloat2LongHashTable;

public final class ImmutableDoubleFloat2LongTable implements DoubleFloat2LongTable, Immutable {

    private static final DoubleFloat2LongTable EMPTY = new ImmutableDoubleFloat2LongTable(new DoubleFloat2LongHashTable());

    private final DoubleFloat2LongTable delegate;

    private ImmutableDoubleFloat2LongTable(DoubleFloat2LongTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleFloat2LongTable of() {
        return EMPTY;
    }

    public static DoubleFloat2LongTable copyOf(DoubleFloat2LongTable source) {
        if (source instanceof ImmutableDoubleFloat2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleFloat2LongHashTable copy = new DoubleFloat2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleFloat2LongTable(copy);
    }

    public static DoubleFloat2LongTable wrap(DoubleFloat2LongTable target) {
        if (target instanceof ImmutableDoubleFloat2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleFloat2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(double row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(double row, float column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(double row, float column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(double row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(double row, float column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(double row, float column, DoubleFloatToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleFloat2LongTableCursor cursor() {
        DoubleFloat2LongTableCursor cursor = delegate.cursor();
        return new DoubleFloat2LongTableCursor() {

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
