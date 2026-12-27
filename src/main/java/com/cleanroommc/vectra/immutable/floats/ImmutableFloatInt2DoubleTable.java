/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.floats.FloatInt2DoubleTable;
import com.cleanroommc.vectra.api.table.floats.FloatInt2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatInt2DoubleHashTable;

public final class ImmutableFloatInt2DoubleTable implements FloatInt2DoubleTable, Immutable {

    private static final FloatInt2DoubleTable EMPTY = new ImmutableFloatInt2DoubleTable(new FloatInt2DoubleHashTable());

    private final FloatInt2DoubleTable delegate;

    private ImmutableFloatInt2DoubleTable(FloatInt2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static FloatInt2DoubleTable of() {
        return EMPTY;
    }

    public static FloatInt2DoubleTable copyOf(FloatInt2DoubleTable source) {
        if (source instanceof ImmutableFloatInt2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatInt2DoubleHashTable copy = new FloatInt2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatInt2DoubleTable(copy);
    }

    public static FloatInt2DoubleTable wrap(FloatInt2DoubleTable target) {
        if (target instanceof ImmutableFloatInt2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatInt2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(float row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(float row, int column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(float row, int column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(float row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(float row, int column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(float row, int column, FloatIntToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatInt2DoubleTableCursor cursor() {
        FloatInt2DoubleTableCursor cursor = delegate.cursor();
        return new FloatInt2DoubleTableCursor() {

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
            public float row() {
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
