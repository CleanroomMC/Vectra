/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatIntToBooleanFunction;
import com.cleanroommc.vectra.api.table.floats.FloatInt2BooleanTable;
import com.cleanroommc.vectra.api.table.floats.FloatInt2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatInt2BooleanHashTable;

public final class ImmutableFloatInt2BooleanTable implements FloatInt2BooleanTable, Immutable {

    private static final FloatInt2BooleanTable EMPTY = new ImmutableFloatInt2BooleanTable(new FloatInt2BooleanHashTable());

    private final FloatInt2BooleanTable delegate;

    private ImmutableFloatInt2BooleanTable(FloatInt2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static FloatInt2BooleanTable of() {
        return EMPTY;
    }

    public static FloatInt2BooleanTable copyOf(FloatInt2BooleanTable source) {
        if (source instanceof ImmutableFloatInt2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatInt2BooleanHashTable copy = new FloatInt2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatInt2BooleanTable(copy);
    }

    public static FloatInt2BooleanTable wrap(FloatInt2BooleanTable target) {
        if (target instanceof ImmutableFloatInt2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatInt2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(float row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(float row, int column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(float row, int column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float row, int column, FloatIntToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatInt2BooleanTableCursor cursor() {
        FloatInt2BooleanTableCursor cursor = delegate.cursor();
        return new FloatInt2BooleanTableCursor() {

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
