/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatLongBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatLongToBooleanFunction;
import com.cleanroommc.vectra.api.table.floats.FloatLong2BooleanTable;
import com.cleanroommc.vectra.api.table.floats.FloatLong2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatLong2BooleanHashTable;

public final class ImmutableFloatLong2BooleanTable implements FloatLong2BooleanTable, Immutable {

    private static final FloatLong2BooleanTable EMPTY = new ImmutableFloatLong2BooleanTable(new FloatLong2BooleanHashTable());

    private final FloatLong2BooleanTable delegate;

    private ImmutableFloatLong2BooleanTable(FloatLong2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static FloatLong2BooleanTable of() {
        return EMPTY;
    }

    public static FloatLong2BooleanTable copyOf(FloatLong2BooleanTable source) {
        if (source instanceof ImmutableFloatLong2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatLong2BooleanHashTable copy = new FloatLong2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatLong2BooleanTable(copy);
    }

    public static FloatLong2BooleanTable wrap(FloatLong2BooleanTable target) {
        if (target instanceof ImmutableFloatLong2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatLong2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(float row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(float row, long column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(float row, long column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float row, long column, FloatLongToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatLong2BooleanTableCursor cursor() {
        FloatLong2BooleanTableCursor cursor = delegate.cursor();
        return new FloatLong2BooleanTableCursor() {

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
