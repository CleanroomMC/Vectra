/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntLongConsumer;
import com.cleanroommc.vectra.api.function.ByteIntToLongFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2LongTable;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteInt2LongHashTable;

public final class ImmutableByteInt2LongTable implements ByteInt2LongTable, Immutable {

    private static final ByteInt2LongTable EMPTY = new ImmutableByteInt2LongTable(new ByteInt2LongHashTable());

    private final ByteInt2LongTable delegate;

    private ImmutableByteInt2LongTable(ByteInt2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ByteInt2LongTable of() {
        return EMPTY;
    }

    public static ByteInt2LongTable copyOf(ByteInt2LongTable source) {
        if (source instanceof ImmutableByteInt2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteInt2LongHashTable copy = new ByteInt2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteInt2LongTable(copy);
    }

    public static ByteInt2LongTable wrap(ByteInt2LongTable target) {
        if (target instanceof ImmutableByteInt2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteInt2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(byte row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(byte row, int column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(byte row, int column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(byte row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(byte row, int column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(byte row, int column, ByteIntToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteInt2LongTableCursor cursor() {
        ByteInt2LongTableCursor cursor = delegate.cursor();
        return new ByteInt2LongTableCursor() {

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
            public int column() {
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
