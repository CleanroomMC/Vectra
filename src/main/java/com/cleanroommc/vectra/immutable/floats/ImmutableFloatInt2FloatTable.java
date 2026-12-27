/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatIntToFloatFunction;
import com.cleanroommc.vectra.api.table.floats.FloatInt2FloatTable;
import com.cleanroommc.vectra.api.table.floats.FloatInt2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatInt2FloatHashTable;

public final class ImmutableFloatInt2FloatTable implements FloatInt2FloatTable, Immutable {

    private static final FloatInt2FloatTable EMPTY = new ImmutableFloatInt2FloatTable(new FloatInt2FloatHashTable());

    private final FloatInt2FloatTable delegate;

    private ImmutableFloatInt2FloatTable(FloatInt2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static FloatInt2FloatTable of() {
        return EMPTY;
    }

    public static FloatInt2FloatTable copyOf(FloatInt2FloatTable source) {
        if (source instanceof ImmutableFloatInt2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatInt2FloatHashTable copy = new FloatInt2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatInt2FloatTable(copy);
    }

    public static FloatInt2FloatTable wrap(FloatInt2FloatTable target) {
        if (target instanceof ImmutableFloatInt2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatInt2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(float row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(float row, int column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(float row, int column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float row, int column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float row, int column, FloatIntToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatInt2FloatTableCursor cursor() {
        FloatInt2FloatTableCursor cursor = delegate.cursor();
        return new FloatInt2FloatTableCursor() {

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
