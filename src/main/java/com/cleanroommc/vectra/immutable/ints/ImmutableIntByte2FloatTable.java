/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntByteFloatConsumer;
import com.cleanroommc.vectra.api.function.IntByteToFloatFunction;
import com.cleanroommc.vectra.api.table.ints.IntByte2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntByte2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntByte2FloatHashTable;

public final class ImmutableIntByte2FloatTable implements IntByte2FloatTable, Immutable {

    private static final IntByte2FloatTable EMPTY = new ImmutableIntByte2FloatTable(new IntByte2FloatHashTable());

    private final IntByte2FloatTable delegate;

    private ImmutableIntByte2FloatTable(IntByte2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static IntByte2FloatTable of() {
        return EMPTY;
    }

    public static IntByte2FloatTable copyOf(IntByte2FloatTable source) {
        if (source instanceof ImmutableIntByte2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntByte2FloatHashTable copy = new IntByte2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntByte2FloatTable(copy);
    }

    public static IntByte2FloatTable wrap(IntByte2FloatTable target) {
        if (target instanceof ImmutableIntByte2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntByte2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(int row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(int row, byte column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(int row, byte column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(int row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(int row, byte column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(int row, byte column, IntByteToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntByte2FloatTableCursor cursor() {
        IntByte2FloatTableCursor cursor = delegate.cursor();
        return new IntByte2FloatTableCursor() {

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
            public int row() {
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
