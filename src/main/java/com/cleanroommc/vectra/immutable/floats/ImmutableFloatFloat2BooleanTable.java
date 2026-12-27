/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatFloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatToBooleanFunction;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2BooleanTable;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatFloat2BooleanHashTable;

public final class ImmutableFloatFloat2BooleanTable implements FloatFloat2BooleanTable, Immutable {

    private static final FloatFloat2BooleanTable EMPTY = new ImmutableFloatFloat2BooleanTable(new FloatFloat2BooleanHashTable());

    private final FloatFloat2BooleanTable delegate;

    private ImmutableFloatFloat2BooleanTable(FloatFloat2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static FloatFloat2BooleanTable of() {
        return EMPTY;
    }

    public static FloatFloat2BooleanTable copyOf(FloatFloat2BooleanTable source) {
        if (source instanceof ImmutableFloatFloat2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatFloat2BooleanHashTable copy = new FloatFloat2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatFloat2BooleanTable(copy);
    }

    public static FloatFloat2BooleanTable wrap(FloatFloat2BooleanTable target) {
        if (target instanceof ImmutableFloatFloat2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatFloat2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(float row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(float row, float column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(float row, float column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float row, float column, FloatFloatToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatFloat2BooleanTableCursor cursor() {
        FloatFloat2BooleanTableCursor cursor = delegate.cursor();
        return new FloatFloat2BooleanTableCursor() {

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
