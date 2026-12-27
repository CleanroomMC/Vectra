/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteByteFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteByteToFloatFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2FloatTable;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteByte2FloatHashTable;

public final class ImmutableByteByte2FloatTable implements ByteByte2FloatTable, Immutable {

    private static final ByteByte2FloatTable EMPTY = new ImmutableByteByte2FloatTable(new ByteByte2FloatHashTable());

    private final ByteByte2FloatTable delegate;

    private ImmutableByteByte2FloatTable(ByteByte2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ByteByte2FloatTable of() {
        return EMPTY;
    }

    public static ByteByte2FloatTable copyOf(ByteByte2FloatTable source) {
        if (source instanceof ImmutableByteByte2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteByte2FloatHashTable copy = new ByteByte2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteByte2FloatTable(copy);
    }

    public static ByteByte2FloatTable wrap(ByteByte2FloatTable target) {
        if (target instanceof ImmutableByteByte2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteByte2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(byte row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(byte row, byte column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(byte row, byte column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte row, byte column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte row, byte column, ByteByteToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteByte2FloatTableCursor cursor() {
        ByteByte2FloatTableCursor cursor = delegate.cursor();
        return new ByteByte2FloatTableCursor() {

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
