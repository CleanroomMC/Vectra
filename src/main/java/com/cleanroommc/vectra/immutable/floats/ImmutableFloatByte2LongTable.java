/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatByteLongConsumer;
import com.cleanroommc.vectra.api.function.FloatByteToLongFunction;
import com.cleanroommc.vectra.api.table.floats.FloatByte2LongTable;
import com.cleanroommc.vectra.api.table.floats.FloatByte2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatByte2LongHashTable;

public final class ImmutableFloatByte2LongTable implements FloatByte2LongTable, Immutable {

    private static final FloatByte2LongTable EMPTY = new ImmutableFloatByte2LongTable(new FloatByte2LongHashTable());

    private final FloatByte2LongTable delegate;

    private ImmutableFloatByte2LongTable(FloatByte2LongTable delegate) {
        this.delegate = delegate;
    }

    public static FloatByte2LongTable of() {
        return EMPTY;
    }

    public static FloatByte2LongTable copyOf(FloatByte2LongTable source) {
        if (source instanceof ImmutableFloatByte2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatByte2LongHashTable copy = new FloatByte2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatByte2LongTable(copy);
    }

    public static FloatByte2LongTable wrap(FloatByte2LongTable target) {
        if (target instanceof ImmutableFloatByte2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatByte2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(float row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(float row, byte column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(float row, byte column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(float row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(float row, byte column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(float row, byte column, FloatByteToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatByte2LongTableCursor cursor() {
        FloatByte2LongTableCursor cursor = delegate.cursor();
        return new FloatByte2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
