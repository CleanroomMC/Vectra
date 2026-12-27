/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatFloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatToDoubleFunction;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2DoubleTable;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatFloat2DoubleHashTable;

public final class ImmutableFloatFloat2DoubleTable implements FloatFloat2DoubleTable, Immutable {

    private static final FloatFloat2DoubleTable EMPTY = new ImmutableFloatFloat2DoubleTable(new FloatFloat2DoubleHashTable());

    private final FloatFloat2DoubleTable delegate;

    private ImmutableFloatFloat2DoubleTable(FloatFloat2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static FloatFloat2DoubleTable of() {
        return EMPTY;
    }

    public static FloatFloat2DoubleTable copyOf(FloatFloat2DoubleTable source) {
        if (source instanceof ImmutableFloatFloat2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatFloat2DoubleHashTable copy = new FloatFloat2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatFloat2DoubleTable(copy);
    }

    public static FloatFloat2DoubleTable wrap(FloatFloat2DoubleTable target) {
        if (target instanceof ImmutableFloatFloat2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatFloat2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(float row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(float row, float column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(float row, float column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(float row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(float row, float column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(float row, float column, FloatFloatToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatFloat2DoubleTableCursor cursor() {
        FloatFloat2DoubleTableCursor cursor = delegate.cursor();
        return new FloatFloat2DoubleTableCursor() {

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
