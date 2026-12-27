/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2DoubleTable;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatDouble2DoubleHashTable;

public final class ImmutableFloatDouble2DoubleTable implements FloatDouble2DoubleTable, Immutable {

    private static final FloatDouble2DoubleTable EMPTY = new ImmutableFloatDouble2DoubleTable(new FloatDouble2DoubleHashTable());

    private final FloatDouble2DoubleTable delegate;

    private ImmutableFloatDouble2DoubleTable(FloatDouble2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static FloatDouble2DoubleTable of() {
        return EMPTY;
    }

    public static FloatDouble2DoubleTable copyOf(FloatDouble2DoubleTable source) {
        if (source instanceof ImmutableFloatDouble2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatDouble2DoubleHashTable copy = new FloatDouble2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatDouble2DoubleTable(copy);
    }

    public static FloatDouble2DoubleTable wrap(FloatDouble2DoubleTable target) {
        if (target instanceof ImmutableFloatDouble2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatDouble2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(float row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(float row, double column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(float row, double column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(float row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(float row, double column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(float row, double column, FloatDoubleToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatDouble2DoubleTableCursor cursor() {
        FloatDouble2DoubleTableCursor cursor = delegate.cursor();
        return new FloatDouble2DoubleTableCursor() {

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
            public double column() {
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
