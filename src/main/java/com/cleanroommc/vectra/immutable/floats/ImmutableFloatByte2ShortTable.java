/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatByteShortConsumer;
import com.cleanroommc.vectra.api.function.FloatByteToShortFunction;
import com.cleanroommc.vectra.api.table.floats.FloatByte2ShortTable;
import com.cleanroommc.vectra.api.table.floats.FloatByte2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatByte2ShortHashTable;

public final class ImmutableFloatByte2ShortTable implements FloatByte2ShortTable, Immutable {

    private static final FloatByte2ShortTable EMPTY = new ImmutableFloatByte2ShortTable(new FloatByte2ShortHashTable());

    private final FloatByte2ShortTable delegate;

    private ImmutableFloatByte2ShortTable(FloatByte2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static FloatByte2ShortTable of() {
        return EMPTY;
    }

    public static FloatByte2ShortTable copyOf(FloatByte2ShortTable source) {
        if (source instanceof ImmutableFloatByte2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatByte2ShortHashTable copy = new FloatByte2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatByte2ShortTable(copy);
    }

    public static FloatByte2ShortTable wrap(FloatByte2ShortTable target) {
        if (target instanceof ImmutableFloatByte2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatByte2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(float row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(float row, byte column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(float row, byte column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(float row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(float row, byte column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(float row, byte column, FloatByteToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatByte2ShortTableCursor cursor() {
        FloatByte2ShortTableCursor cursor = delegate.cursor();
        return new FloatByte2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
