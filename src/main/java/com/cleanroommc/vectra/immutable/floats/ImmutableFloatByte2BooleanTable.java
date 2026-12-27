/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatByteToBooleanFunction;
import com.cleanroommc.vectra.api.table.floats.FloatByte2BooleanTable;
import com.cleanroommc.vectra.api.table.floats.FloatByte2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatByte2BooleanHashTable;

public final class ImmutableFloatByte2BooleanTable implements FloatByte2BooleanTable, Immutable {

    private static final FloatByte2BooleanTable EMPTY = new ImmutableFloatByte2BooleanTable(new FloatByte2BooleanHashTable());

    private final FloatByte2BooleanTable delegate;

    private ImmutableFloatByte2BooleanTable(FloatByte2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static FloatByte2BooleanTable of() {
        return EMPTY;
    }

    public static FloatByte2BooleanTable copyOf(FloatByte2BooleanTable source) {
        if (source instanceof ImmutableFloatByte2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatByte2BooleanHashTable copy = new FloatByte2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatByte2BooleanTable(copy);
    }

    public static FloatByte2BooleanTable wrap(FloatByte2BooleanTable target) {
        if (target instanceof ImmutableFloatByte2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatByte2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(float row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(float row, byte column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(float row, byte column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float row, byte column, FloatByteToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatByte2BooleanTableCursor cursor() {
        FloatByte2BooleanTableCursor cursor = delegate.cursor();
        return new FloatByte2BooleanTableCursor() {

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
