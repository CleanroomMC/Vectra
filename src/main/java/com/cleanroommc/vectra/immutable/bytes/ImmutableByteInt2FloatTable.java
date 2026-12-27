/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteIntToFloatFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2FloatTable;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteInt2FloatHashTable;

public final class ImmutableByteInt2FloatTable implements ByteInt2FloatTable, Immutable {

    private static final ByteInt2FloatTable EMPTY = new ImmutableByteInt2FloatTable(new ByteInt2FloatHashTable());

    private final ByteInt2FloatTable delegate;

    private ImmutableByteInt2FloatTable(ByteInt2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ByteInt2FloatTable of() {
        return EMPTY;
    }

    public static ByteInt2FloatTable copyOf(ByteInt2FloatTable source) {
        if (source instanceof ImmutableByteInt2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteInt2FloatHashTable copy = new ByteInt2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteInt2FloatTable(copy);
    }

    public static ByteInt2FloatTable wrap(ByteInt2FloatTable target) {
        if (target instanceof ImmutableByteInt2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteInt2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(byte row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(byte row, int column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(byte row, int column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte row, int column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte row, int column, ByteIntToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteInt2FloatTableCursor cursor() {
        ByteInt2FloatTableCursor cursor = delegate.cursor();
        return new ByteInt2FloatTableCursor() {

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
            public byte row() {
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
