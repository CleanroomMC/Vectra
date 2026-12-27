/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatLongConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatToLongFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2LongTable;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteFloat2LongHashTable;

public final class ImmutableByteFloat2LongTable implements ByteFloat2LongTable, Immutable {

    private static final ByteFloat2LongTable EMPTY = new ImmutableByteFloat2LongTable(new ByteFloat2LongHashTable());

    private final ByteFloat2LongTable delegate;

    private ImmutableByteFloat2LongTable(ByteFloat2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ByteFloat2LongTable of() {
        return EMPTY;
    }

    public static ByteFloat2LongTable copyOf(ByteFloat2LongTable source) {
        if (source instanceof ImmutableByteFloat2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteFloat2LongHashTable copy = new ByteFloat2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteFloat2LongTable(copy);
    }

    public static ByteFloat2LongTable wrap(ByteFloat2LongTable target) {
        if (target instanceof ImmutableByteFloat2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteFloat2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(byte row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(byte row, float column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(byte row, float column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(byte row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(byte row, float column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(byte row, float column, ByteFloatToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteFloat2LongTableCursor cursor() {
        ByteFloat2LongTableCursor cursor = delegate.cursor();
        return new ByteFloat2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
