/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatByteFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatByteToFloatFunction;
import com.cleanroommc.vectra.api.table.floats.FloatByte2FloatTable;
import com.cleanroommc.vectra.api.table.floats.FloatByte2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatByte2FloatHashTable;

public final class ImmutableFloatByte2FloatTable implements FloatByte2FloatTable, Immutable {

    private static final FloatByte2FloatTable EMPTY = new ImmutableFloatByte2FloatTable(new FloatByte2FloatHashTable());

    private final FloatByte2FloatTable delegate;

    private ImmutableFloatByte2FloatTable(FloatByte2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static FloatByte2FloatTable of() {
        return EMPTY;
    }

    public static FloatByte2FloatTable copyOf(FloatByte2FloatTable source) {
        if (source instanceof ImmutableFloatByte2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatByte2FloatHashTable copy = new FloatByte2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatByte2FloatTable(copy);
    }

    public static FloatByte2FloatTable wrap(FloatByte2FloatTable target) {
        if (target instanceof ImmutableFloatByte2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatByte2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(float row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(float row, byte column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(float row, byte column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float row, byte column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float row, byte column, FloatByteToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatByte2FloatTableCursor cursor() {
        FloatByte2FloatTableCursor cursor = delegate.cursor();
        return new FloatByte2FloatTableCursor() {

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
