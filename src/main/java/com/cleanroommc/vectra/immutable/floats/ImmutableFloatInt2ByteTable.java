/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntByteConsumer;
import com.cleanroommc.vectra.api.function.FloatIntToByteFunction;
import com.cleanroommc.vectra.api.table.floats.FloatInt2ByteTable;
import com.cleanroommc.vectra.api.table.floats.FloatInt2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatInt2ByteHashTable;

public final class ImmutableFloatInt2ByteTable implements FloatInt2ByteTable, Immutable {

    private static final FloatInt2ByteTable EMPTY = new ImmutableFloatInt2ByteTable(new FloatInt2ByteHashTable());

    private final FloatInt2ByteTable delegate;

    private ImmutableFloatInt2ByteTable(FloatInt2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static FloatInt2ByteTable of() {
        return EMPTY;
    }

    public static FloatInt2ByteTable copyOf(FloatInt2ByteTable source) {
        if (source instanceof ImmutableFloatInt2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatInt2ByteHashTable copy = new FloatInt2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatInt2ByteTable(copy);
    }

    public static FloatInt2ByteTable wrap(FloatInt2ByteTable target) {
        if (target instanceof ImmutableFloatInt2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatInt2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(float row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(float row, int column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(float row, int column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(float row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(float row, int column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(float row, int column, FloatIntToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatInt2ByteTableCursor cursor() {
        FloatInt2ByteTableCursor cursor = delegate.cursor();
        return new FloatInt2ByteTableCursor() {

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
            public int column() {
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
