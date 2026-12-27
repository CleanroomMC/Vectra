/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatCharDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatCharToDoubleFunction;
import com.cleanroommc.vectra.api.table.floats.FloatChar2DoubleTable;
import com.cleanroommc.vectra.api.table.floats.FloatChar2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatChar2DoubleHashTable;

public final class ImmutableFloatChar2DoubleTable implements FloatChar2DoubleTable, Immutable {

    private static final FloatChar2DoubleTable EMPTY = new ImmutableFloatChar2DoubleTable(new FloatChar2DoubleHashTable());

    private final FloatChar2DoubleTable delegate;

    private ImmutableFloatChar2DoubleTable(FloatChar2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static FloatChar2DoubleTable of() {
        return EMPTY;
    }

    public static FloatChar2DoubleTable copyOf(FloatChar2DoubleTable source) {
        if (source instanceof ImmutableFloatChar2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatChar2DoubleHashTable copy = new FloatChar2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatChar2DoubleTable(copy);
    }

    public static FloatChar2DoubleTable wrap(FloatChar2DoubleTable target) {
        if (target instanceof ImmutableFloatChar2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatChar2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(float row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(float row, char column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(float row, char column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(float row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(float row, char column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(float row, char column, FloatCharToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatChar2DoubleTableCursor cursor() {
        FloatChar2DoubleTableCursor cursor = delegate.cursor();
        return new FloatChar2DoubleTableCursor() {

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
