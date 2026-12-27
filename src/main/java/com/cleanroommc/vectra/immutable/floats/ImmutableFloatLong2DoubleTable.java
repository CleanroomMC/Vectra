/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatLongDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatLongToDoubleFunction;
import com.cleanroommc.vectra.api.table.floats.FloatLong2DoubleTable;
import com.cleanroommc.vectra.api.table.floats.FloatLong2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatLong2DoubleHashTable;

public final class ImmutableFloatLong2DoubleTable implements FloatLong2DoubleTable, Immutable {

    private static final FloatLong2DoubleTable EMPTY = new ImmutableFloatLong2DoubleTable(new FloatLong2DoubleHashTable());

    private final FloatLong2DoubleTable delegate;

    private ImmutableFloatLong2DoubleTable(FloatLong2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static FloatLong2DoubleTable of() {
        return EMPTY;
    }

    public static FloatLong2DoubleTable copyOf(FloatLong2DoubleTable source) {
        if (source instanceof ImmutableFloatLong2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatLong2DoubleHashTable copy = new FloatLong2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatLong2DoubleTable(copy);
    }

    public static FloatLong2DoubleTable wrap(FloatLong2DoubleTable target) {
        if (target instanceof ImmutableFloatLong2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatLong2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(float row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(float row, long column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(float row, long column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(float row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(float row, long column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(float row, long column, FloatLongToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatLong2DoubleTableCursor cursor() {
        FloatLong2DoubleTableCursor cursor = delegate.cursor();
        return new FloatLong2DoubleTableCursor() {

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
            public long column() {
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
