/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatFloatByteConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatToByteFunction;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2ByteTable;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatFloat2ByteHashTable;

public final class ImmutableFloatFloat2ByteTable implements FloatFloat2ByteTable, Immutable {

    private static final FloatFloat2ByteTable EMPTY = new ImmutableFloatFloat2ByteTable(new FloatFloat2ByteHashTable());

    private final FloatFloat2ByteTable delegate;

    private ImmutableFloatFloat2ByteTable(FloatFloat2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static FloatFloat2ByteTable of() {
        return EMPTY;
    }

    public static FloatFloat2ByteTable copyOf(FloatFloat2ByteTable source) {
        if (source instanceof ImmutableFloatFloat2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatFloat2ByteHashTable copy = new FloatFloat2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatFloat2ByteTable(copy);
    }

    public static FloatFloat2ByteTable wrap(FloatFloat2ByteTable target) {
        if (target instanceof ImmutableFloatFloat2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatFloat2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(float row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(float row, float column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(float row, float column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(float row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(float row, float column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(float row, float column, FloatFloatToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatFloat2ByteTableCursor cursor() {
        FloatFloat2ByteTableCursor cursor = delegate.cursor();
        return new FloatFloat2ByteTableCursor() {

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
            public float column() {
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
