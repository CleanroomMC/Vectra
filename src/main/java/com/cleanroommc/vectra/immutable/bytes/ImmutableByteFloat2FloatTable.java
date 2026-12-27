/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatToFloatFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2FloatTable;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteFloat2FloatHashTable;

public final class ImmutableByteFloat2FloatTable implements ByteFloat2FloatTable, Immutable {

    private static final ByteFloat2FloatTable EMPTY = new ImmutableByteFloat2FloatTable(new ByteFloat2FloatHashTable());

    private final ByteFloat2FloatTable delegate;

    private ImmutableByteFloat2FloatTable(ByteFloat2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ByteFloat2FloatTable of() {
        return EMPTY;
    }

    public static ByteFloat2FloatTable copyOf(ByteFloat2FloatTable source) {
        if (source instanceof ImmutableByteFloat2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteFloat2FloatHashTable copy = new ByteFloat2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteFloat2FloatTable(copy);
    }

    public static ByteFloat2FloatTable wrap(ByteFloat2FloatTable target) {
        if (target instanceof ImmutableByteFloat2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteFloat2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(byte row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(byte row, float column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(byte row, float column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte row, float column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte row, float column, ByteFloatToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteFloat2FloatTableCursor cursor() {
        ByteFloat2FloatTableCursor cursor = delegate.cursor();
        return new ByteFloat2FloatTableCursor() {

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
            public float column() {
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
