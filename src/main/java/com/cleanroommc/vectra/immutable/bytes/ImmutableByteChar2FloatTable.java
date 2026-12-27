/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteCharToFloatFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2FloatTable;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteChar2FloatHashTable;

public final class ImmutableByteChar2FloatTable implements ByteChar2FloatTable, Immutable {

    private static final ByteChar2FloatTable EMPTY = new ImmutableByteChar2FloatTable(new ByteChar2FloatHashTable());

    private final ByteChar2FloatTable delegate;

    private ImmutableByteChar2FloatTable(ByteChar2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ByteChar2FloatTable of() {
        return EMPTY;
    }

    public static ByteChar2FloatTable copyOf(ByteChar2FloatTable source) {
        if (source instanceof ImmutableByteChar2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteChar2FloatHashTable copy = new ByteChar2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteChar2FloatTable(copy);
    }

    public static ByteChar2FloatTable wrap(ByteChar2FloatTable target) {
        if (target instanceof ImmutableByteChar2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteChar2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(byte row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(byte row, char column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(byte row, char column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte row, char column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte row, char column, ByteCharToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteChar2FloatTableCursor cursor() {
        ByteChar2FloatTableCursor cursor = delegate.cursor();
        return new ByteChar2FloatTableCursor() {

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
            public char column() {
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
