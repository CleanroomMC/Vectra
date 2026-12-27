/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortLongConsumer;
import com.cleanroommc.vectra.api.function.ByteShortToLongFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2LongTable;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteShort2LongHashTable;

public final class ImmutableByteShort2LongTable implements ByteShort2LongTable, Immutable {

    private static final ByteShort2LongTable EMPTY = new ImmutableByteShort2LongTable(new ByteShort2LongHashTable());

    private final ByteShort2LongTable delegate;

    private ImmutableByteShort2LongTable(ByteShort2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ByteShort2LongTable of() {
        return EMPTY;
    }

    public static ByteShort2LongTable copyOf(ByteShort2LongTable source) {
        if (source instanceof ImmutableByteShort2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteShort2LongHashTable copy = new ByteShort2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteShort2LongTable(copy);
    }

    public static ByteShort2LongTable wrap(ByteShort2LongTable target) {
        if (target instanceof ImmutableByteShort2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteShort2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(byte row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(byte row, short column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(byte row, short column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(byte row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(byte row, short column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(byte row, short column, ByteShortToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteShort2LongTableCursor cursor() {
        ByteShort2LongTableCursor cursor = delegate.cursor();
        return new ByteShort2LongTableCursor() {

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
