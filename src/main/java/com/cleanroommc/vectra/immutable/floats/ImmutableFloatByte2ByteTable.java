/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatByteByteConsumer;
import com.cleanroommc.vectra.api.function.FloatByteToByteFunction;
import com.cleanroommc.vectra.api.table.floats.FloatByte2ByteTable;
import com.cleanroommc.vectra.api.table.floats.FloatByte2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatByte2ByteHashTable;

public final class ImmutableFloatByte2ByteTable implements FloatByte2ByteTable, Immutable {

    private static final FloatByte2ByteTable EMPTY = new ImmutableFloatByte2ByteTable(new FloatByte2ByteHashTable());

    private final FloatByte2ByteTable delegate;

    private ImmutableFloatByte2ByteTable(FloatByte2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static FloatByte2ByteTable of() {
        return EMPTY;
    }

    public static FloatByte2ByteTable copyOf(FloatByte2ByteTable source) {
        if (source instanceof ImmutableFloatByte2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatByte2ByteHashTable copy = new FloatByte2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatByte2ByteTable(copy);
    }

    public static FloatByte2ByteTable wrap(FloatByte2ByteTable target) {
        if (target instanceof ImmutableFloatByte2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatByte2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(float row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(float row, byte column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(float row, byte column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(float row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(float row, byte column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(float row, byte column, FloatByteToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatByte2ByteTableCursor cursor() {
        FloatByte2ByteTableCursor cursor = delegate.cursor();
        return new FloatByte2ByteTableCursor() {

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
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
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
