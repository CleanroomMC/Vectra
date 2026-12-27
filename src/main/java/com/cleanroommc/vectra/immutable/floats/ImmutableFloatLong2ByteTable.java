/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatLongByteConsumer;
import com.cleanroommc.vectra.api.function.FloatLongToByteFunction;
import com.cleanroommc.vectra.api.table.floats.FloatLong2ByteTable;
import com.cleanroommc.vectra.api.table.floats.FloatLong2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatLong2ByteHashTable;

public final class ImmutableFloatLong2ByteTable implements FloatLong2ByteTable, Immutable {

    private static final FloatLong2ByteTable EMPTY = new ImmutableFloatLong2ByteTable(new FloatLong2ByteHashTable());

    private final FloatLong2ByteTable delegate;

    private ImmutableFloatLong2ByteTable(FloatLong2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static FloatLong2ByteTable of() {
        return EMPTY;
    }

    public static FloatLong2ByteTable copyOf(FloatLong2ByteTable source) {
        if (source instanceof ImmutableFloatLong2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatLong2ByteHashTable copy = new FloatLong2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatLong2ByteTable(copy);
    }

    public static FloatLong2ByteTable wrap(FloatLong2ByteTable target) {
        if (target instanceof ImmutableFloatLong2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatLong2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(float row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(float row, long column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(float row, long column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(float row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(float row, long column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(float row, long column, FloatLongToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatLong2ByteTableCursor cursor() {
        FloatLong2ByteTableCursor cursor = delegate.cursor();
        return new FloatLong2ByteTableCursor() {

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
