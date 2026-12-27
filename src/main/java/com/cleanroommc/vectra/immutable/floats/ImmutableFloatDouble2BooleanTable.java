/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatDoubleToBooleanFunction;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2BooleanTable;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatDouble2BooleanHashTable;

public final class ImmutableFloatDouble2BooleanTable implements FloatDouble2BooleanTable, Immutable {

    private static final FloatDouble2BooleanTable EMPTY = new ImmutableFloatDouble2BooleanTable(new FloatDouble2BooleanHashTable());

    private final FloatDouble2BooleanTable delegate;

    private ImmutableFloatDouble2BooleanTable(FloatDouble2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static FloatDouble2BooleanTable of() {
        return EMPTY;
    }

    public static FloatDouble2BooleanTable copyOf(FloatDouble2BooleanTable source) {
        if (source instanceof ImmutableFloatDouble2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatDouble2BooleanHashTable copy = new FloatDouble2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatDouble2BooleanTable(copy);
    }

    public static FloatDouble2BooleanTable wrap(FloatDouble2BooleanTable target) {
        if (target instanceof ImmutableFloatDouble2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatDouble2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(float row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(float row, double column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(float row, double column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float row, double column, FloatDoubleToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatDouble2BooleanTableCursor cursor() {
        FloatDouble2BooleanTableCursor cursor = delegate.cursor();
        return new FloatDouble2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
