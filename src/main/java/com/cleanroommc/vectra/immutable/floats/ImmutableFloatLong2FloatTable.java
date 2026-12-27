/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatLongFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatLongToFloatFunction;
import com.cleanroommc.vectra.api.table.floats.FloatLong2FloatTable;
import com.cleanroommc.vectra.api.table.floats.FloatLong2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatLong2FloatHashTable;

public final class ImmutableFloatLong2FloatTable implements FloatLong2FloatTable, Immutable {

    private static final FloatLong2FloatTable EMPTY = new ImmutableFloatLong2FloatTable(new FloatLong2FloatHashTable());

    private final FloatLong2FloatTable delegate;

    private ImmutableFloatLong2FloatTable(FloatLong2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static FloatLong2FloatTable of() {
        return EMPTY;
    }

    public static FloatLong2FloatTable copyOf(FloatLong2FloatTable source) {
        if (source instanceof ImmutableFloatLong2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatLong2FloatHashTable copy = new FloatLong2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatLong2FloatTable(copy);
    }

    public static FloatLong2FloatTable wrap(FloatLong2FloatTable target) {
        if (target instanceof ImmutableFloatLong2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatLong2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(float row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(float row, long column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(float row, long column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float row, long column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float row, long column, FloatLongToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatLong2FloatTableCursor cursor() {
        FloatLong2FloatTableCursor cursor = delegate.cursor();
        return new FloatLong2FloatTableCursor() {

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
