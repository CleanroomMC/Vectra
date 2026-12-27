/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatByteToDoubleFunction;
import com.cleanroommc.vectra.api.table.floats.FloatByte2DoubleTable;
import com.cleanroommc.vectra.api.table.floats.FloatByte2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatByte2DoubleHashTable;

public final class ImmutableFloatByte2DoubleTable implements FloatByte2DoubleTable, Immutable {

    private static final FloatByte2DoubleTable EMPTY = new ImmutableFloatByte2DoubleTable(new FloatByte2DoubleHashTable());

    private final FloatByte2DoubleTable delegate;

    private ImmutableFloatByte2DoubleTable(FloatByte2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static FloatByte2DoubleTable of() {
        return EMPTY;
    }

    public static FloatByte2DoubleTable copyOf(FloatByte2DoubleTable source) {
        if (source instanceof ImmutableFloatByte2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatByte2DoubleHashTable copy = new FloatByte2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatByte2DoubleTable(copy);
    }

    public static FloatByte2DoubleTable wrap(FloatByte2DoubleTable target) {
        if (target instanceof ImmutableFloatByte2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatByte2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(float row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(float row, byte column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(float row, byte column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(float row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(float row, byte column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(float row, byte column, FloatByteToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatByte2DoubleTableCursor cursor() {
        FloatByte2DoubleTableCursor cursor = delegate.cursor();
        return new FloatByte2DoubleTableCursor() {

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
            public byte column() {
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
