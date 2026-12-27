/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatToFloatFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2FloatTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleFloat2FloatHashTable;

public final class ImmutableDoubleFloat2FloatTable implements DoubleFloat2FloatTable, Immutable {

    private static final DoubleFloat2FloatTable EMPTY = new ImmutableDoubleFloat2FloatTable(new DoubleFloat2FloatHashTable());

    private final DoubleFloat2FloatTable delegate;

    private ImmutableDoubleFloat2FloatTable(DoubleFloat2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleFloat2FloatTable of() {
        return EMPTY;
    }

    public static DoubleFloat2FloatTable copyOf(DoubleFloat2FloatTable source) {
        if (source instanceof ImmutableDoubleFloat2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleFloat2FloatHashTable copy = new DoubleFloat2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleFloat2FloatTable(copy);
    }

    public static DoubleFloat2FloatTable wrap(DoubleFloat2FloatTable target) {
        if (target instanceof ImmutableDoubleFloat2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleFloat2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(double row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(double row, float column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(double row, float column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double row, float column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double row, float column, DoubleFloatToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleFloat2FloatTableCursor cursor() {
        DoubleFloat2FloatTableCursor cursor = delegate.cursor();
        return new DoubleFloat2FloatTableCursor() {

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
