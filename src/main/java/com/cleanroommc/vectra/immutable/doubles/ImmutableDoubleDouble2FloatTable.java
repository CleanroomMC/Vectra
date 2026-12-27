/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoubleToFloatFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2FloatTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2FloatHashTable;

public final class ImmutableDoubleDouble2FloatTable implements DoubleDouble2FloatTable, Immutable {

    private static final DoubleDouble2FloatTable EMPTY = new ImmutableDoubleDouble2FloatTable(new DoubleDouble2FloatHashTable());

    private final DoubleDouble2FloatTable delegate;

    private ImmutableDoubleDouble2FloatTable(DoubleDouble2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleDouble2FloatTable of() {
        return EMPTY;
    }

    public static DoubleDouble2FloatTable copyOf(DoubleDouble2FloatTable source) {
        if (source instanceof ImmutableDoubleDouble2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleDouble2FloatHashTable copy = new DoubleDouble2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleDouble2FloatTable(copy);
    }

    public static DoubleDouble2FloatTable wrap(DoubleDouble2FloatTable target) {
        if (target instanceof ImmutableDoubleDouble2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleDouble2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(double row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(double row, double column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(double row, double column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double row, double column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double row, double column, DoubleDoubleToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleDouble2FloatTableCursor cursor() {
        DoubleDouble2FloatTableCursor cursor = delegate.cursor();
        return new DoubleDouble2FloatTableCursor() {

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
