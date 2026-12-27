/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteDoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteDoubleToFloatFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2FloatTable;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteDouble2FloatHashTable;

public final class ImmutableByteDouble2FloatTable implements ByteDouble2FloatTable, Immutable {

    private static final ByteDouble2FloatTable EMPTY = new ImmutableByteDouble2FloatTable(new ByteDouble2FloatHashTable());

    private final ByteDouble2FloatTable delegate;

    private ImmutableByteDouble2FloatTable(ByteDouble2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ByteDouble2FloatTable of() {
        return EMPTY;
    }

    public static ByteDouble2FloatTable copyOf(ByteDouble2FloatTable source) {
        if (source instanceof ImmutableByteDouble2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteDouble2FloatHashTable copy = new ByteDouble2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteDouble2FloatTable(copy);
    }

    public static ByteDouble2FloatTable wrap(ByteDouble2FloatTable target) {
        if (target instanceof ImmutableByteDouble2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteDouble2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(byte row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(byte row, double column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(byte row, double column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte row, double column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte row, double column, ByteDoubleToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteDouble2FloatTableCursor cursor() {
        ByteDouble2FloatTableCursor cursor = delegate.cursor();
        return new ByteDouble2FloatTableCursor() {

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
            public double column() {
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
