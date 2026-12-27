/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatDoubleToFloatFunction;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2FloatTable;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatDouble2FloatHashTable;

public final class ImmutableFloatDouble2FloatTable implements FloatDouble2FloatTable, Immutable {

    private static final FloatDouble2FloatTable EMPTY = new ImmutableFloatDouble2FloatTable(new FloatDouble2FloatHashTable());

    private final FloatDouble2FloatTable delegate;

    private ImmutableFloatDouble2FloatTable(FloatDouble2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static FloatDouble2FloatTable of() {
        return EMPTY;
    }

    public static FloatDouble2FloatTable copyOf(FloatDouble2FloatTable source) {
        if (source instanceof ImmutableFloatDouble2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatDouble2FloatHashTable copy = new FloatDouble2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatDouble2FloatTable(copy);
    }

    public static FloatDouble2FloatTable wrap(FloatDouble2FloatTable target) {
        if (target instanceof ImmutableFloatDouble2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatDouble2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(float row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(float row, double column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(float row, double column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float row, double column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float row, double column, FloatDoubleToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatDouble2FloatTableCursor cursor() {
        FloatDouble2FloatTableCursor cursor = delegate.cursor();
        return new FloatDouble2FloatTableCursor() {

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
