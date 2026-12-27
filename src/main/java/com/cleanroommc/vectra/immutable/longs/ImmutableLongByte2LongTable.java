/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongByteLongConsumer;
import com.cleanroommc.vectra.api.function.LongByteToLongFunction;
import com.cleanroommc.vectra.api.table.longs.LongByte2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongByte2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongByte2LongHashTable;

public final class ImmutableLongByte2LongTable implements LongByte2LongTable, Immutable {

    private static final LongByte2LongTable EMPTY = new ImmutableLongByte2LongTable(new LongByte2LongHashTable());

    private final LongByte2LongTable delegate;

    private ImmutableLongByte2LongTable(LongByte2LongTable delegate) {
        this.delegate = delegate;
    }

    public static LongByte2LongTable of() {
        return EMPTY;
    }

    public static LongByte2LongTable copyOf(LongByte2LongTable source) {
        if (source instanceof ImmutableLongByte2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongByte2LongHashTable copy = new LongByte2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongByte2LongTable(copy);
    }

    public static LongByte2LongTable wrap(LongByte2LongTable target) {
        if (target instanceof ImmutableLongByte2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongByte2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(long row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(long row, byte column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(long row, byte column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(long row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(long row, byte column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(long row, byte column, LongByteToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongByte2LongTableCursor cursor() {
        LongByte2LongTableCursor cursor = delegate.cursor();
        return new LongByte2LongTableCursor() {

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
            public long row() {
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
