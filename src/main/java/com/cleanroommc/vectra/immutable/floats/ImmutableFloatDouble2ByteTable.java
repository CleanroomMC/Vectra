/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleByteConsumer;
import com.cleanroommc.vectra.api.function.FloatDoubleToByteFunction;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2ByteTable;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatDouble2ByteHashTable;

public final class ImmutableFloatDouble2ByteTable implements FloatDouble2ByteTable, Immutable {

    private static final FloatDouble2ByteTable EMPTY = new ImmutableFloatDouble2ByteTable(new FloatDouble2ByteHashTable());

    private final FloatDouble2ByteTable delegate;

    private ImmutableFloatDouble2ByteTable(FloatDouble2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static FloatDouble2ByteTable of() {
        return EMPTY;
    }

    public static FloatDouble2ByteTable copyOf(FloatDouble2ByteTable source) {
        if (source instanceof ImmutableFloatDouble2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatDouble2ByteHashTable copy = new FloatDouble2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatDouble2ByteTable(copy);
    }

    public static FloatDouble2ByteTable wrap(FloatDouble2ByteTable target) {
        if (target instanceof ImmutableFloatDouble2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatDouble2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(float row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(float row, double column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(float row, double column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(float row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(float row, double column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(float row, double column, FloatDoubleToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatDouble2ByteTableCursor cursor() {
        FloatDouble2ByteTableCursor cursor = delegate.cursor();
        return new FloatDouble2ByteTableCursor() {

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
            public double column() {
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
