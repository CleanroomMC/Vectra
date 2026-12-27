/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteByteLongConsumer;
import com.cleanroommc.vectra.api.function.ByteByteToLongFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2LongTable;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteByte2LongHashTable;

public final class ImmutableByteByte2LongTable implements ByteByte2LongTable, Immutable {

    private static final ByteByte2LongTable EMPTY = new ImmutableByteByte2LongTable(new ByteByte2LongHashTable());

    private final ByteByte2LongTable delegate;

    private ImmutableByteByte2LongTable(ByteByte2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ByteByte2LongTable of() {
        return EMPTY;
    }

    public static ByteByte2LongTable copyOf(ByteByte2LongTable source) {
        if (source instanceof ImmutableByteByte2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteByte2LongHashTable copy = new ByteByte2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteByte2LongTable(copy);
    }

    public static ByteByte2LongTable wrap(ByteByte2LongTable target) {
        if (target instanceof ImmutableByteByte2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteByte2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(byte row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(byte row, byte column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(byte row, byte column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(byte row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(byte row, byte column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(byte row, byte column, ByteByteToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteByte2LongTableCursor cursor() {
        ByteByte2LongTableCursor cursor = delegate.cursor();
        return new ByteByte2LongTableCursor() {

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
            public byte column() {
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
