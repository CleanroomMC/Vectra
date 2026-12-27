/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongByteShortConsumer;
import com.cleanroommc.vectra.api.function.LongByteToShortFunction;
import com.cleanroommc.vectra.api.table.longs.LongByte2ShortTable;
import com.cleanroommc.vectra.api.table.longs.LongByte2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongByte2ShortHashTable;

public final class ImmutableLongByte2ShortTable implements LongByte2ShortTable, Immutable {

    private static final LongByte2ShortTable EMPTY = new ImmutableLongByte2ShortTable(new LongByte2ShortHashTable());

    private final LongByte2ShortTable delegate;

    private ImmutableLongByte2ShortTable(LongByte2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static LongByte2ShortTable of() {
        return EMPTY;
    }

    public static LongByte2ShortTable copyOf(LongByte2ShortTable source) {
        if (source instanceof ImmutableLongByte2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongByte2ShortHashTable copy = new LongByte2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongByte2ShortTable(copy);
    }

    public static LongByte2ShortTable wrap(LongByte2ShortTable target) {
        if (target instanceof ImmutableLongByte2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongByte2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(long row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(long row, byte column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(long row, byte column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(long row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(long row, byte column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(long row, byte column, LongByteToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongByte2ShortTableCursor cursor() {
        LongByte2ShortTableCursor cursor = delegate.cursor();
        return new LongByte2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
