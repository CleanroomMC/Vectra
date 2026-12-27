/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatShortToDoubleFunction;
import com.cleanroommc.vectra.api.table.floats.FloatShort2DoubleTable;
import com.cleanroommc.vectra.api.table.floats.FloatShort2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatShort2DoubleHashTable;

public final class ImmutableFloatShort2DoubleTable implements FloatShort2DoubleTable, Immutable {

    private static final FloatShort2DoubleTable EMPTY = new ImmutableFloatShort2DoubleTable(new FloatShort2DoubleHashTable());

    private final FloatShort2DoubleTable delegate;

    private ImmutableFloatShort2DoubleTable(FloatShort2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static FloatShort2DoubleTable of() {
        return EMPTY;
    }

    public static FloatShort2DoubleTable copyOf(FloatShort2DoubleTable source) {
        if (source instanceof ImmutableFloatShort2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatShort2DoubleHashTable copy = new FloatShort2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatShort2DoubleTable(copy);
    }

    public static FloatShort2DoubleTable wrap(FloatShort2DoubleTable target) {
        if (target instanceof ImmutableFloatShort2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatShort2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(float row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(float row, short column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(float row, short column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(float row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(float row, short column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(float row, short column, FloatShortToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatShort2DoubleTableCursor cursor() {
        FloatShort2DoubleTableCursor cursor = delegate.cursor();
        return new FloatShort2DoubleTableCursor() {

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
            public short column() {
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
