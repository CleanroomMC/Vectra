/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntToFloatFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2FloatTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleInt2FloatHashTable;

public final class ImmutableDoubleInt2FloatTable implements DoubleInt2FloatTable, Immutable {

    private static final DoubleInt2FloatTable EMPTY = new ImmutableDoubleInt2FloatTable(new DoubleInt2FloatHashTable());

    private final DoubleInt2FloatTable delegate;

    private ImmutableDoubleInt2FloatTable(DoubleInt2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleInt2FloatTable of() {
        return EMPTY;
    }

    public static DoubleInt2FloatTable copyOf(DoubleInt2FloatTable source) {
        if (source instanceof ImmutableDoubleInt2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleInt2FloatHashTable copy = new DoubleInt2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleInt2FloatTable(copy);
    }

    public static DoubleInt2FloatTable wrap(DoubleInt2FloatTable target) {
        if (target instanceof ImmutableDoubleInt2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleInt2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(double row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(double row, int column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(double row, int column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double row, int column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double row, int column, DoubleIntToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleInt2FloatTableCursor cursor() {
        DoubleInt2FloatTableCursor cursor = delegate.cursor();
        return new DoubleInt2FloatTableCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
