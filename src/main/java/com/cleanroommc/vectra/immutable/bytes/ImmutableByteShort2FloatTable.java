/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteShortToFloatFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2FloatTable;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteShort2FloatHashTable;

public final class ImmutableByteShort2FloatTable implements ByteShort2FloatTable, Immutable {

    private static final ByteShort2FloatTable EMPTY = new ImmutableByteShort2FloatTable(new ByteShort2FloatHashTable());

    private final ByteShort2FloatTable delegate;

    private ImmutableByteShort2FloatTable(ByteShort2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ByteShort2FloatTable of() {
        return EMPTY;
    }

    public static ByteShort2FloatTable copyOf(ByteShort2FloatTable source) {
        if (source instanceof ImmutableByteShort2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteShort2FloatHashTable copy = new ByteShort2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteShort2FloatTable(copy);
    }

    public static ByteShort2FloatTable wrap(ByteShort2FloatTable target) {
        if (target instanceof ImmutableByteShort2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteShort2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(byte row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(byte row, short column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(byte row, short column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte row, short column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte row, short column, ByteShortToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteShort2FloatTableCursor cursor() {
        ByteShort2FloatTableCursor cursor = delegate.cursor();
        return new ByteShort2FloatTableCursor() {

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
            public short column() {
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
