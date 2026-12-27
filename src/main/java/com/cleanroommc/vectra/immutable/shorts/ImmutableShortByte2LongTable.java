/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortByteLongConsumer;
import com.cleanroommc.vectra.api.function.ShortByteToLongFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2LongTable;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortByte2LongHashTable;

public final class ImmutableShortByte2LongTable implements ShortByte2LongTable, Immutable {

    private static final ShortByte2LongTable EMPTY = new ImmutableShortByte2LongTable(new ShortByte2LongHashTable());

    private final ShortByte2LongTable delegate;

    private ImmutableShortByte2LongTable(ShortByte2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ShortByte2LongTable of() {
        return EMPTY;
    }

    public static ShortByte2LongTable copyOf(ShortByte2LongTable source) {
        if (source instanceof ImmutableShortByte2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortByte2LongHashTable copy = new ShortByte2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortByte2LongTable(copy);
    }

    public static ShortByte2LongTable wrap(ShortByte2LongTable target) {
        if (target instanceof ImmutableShortByte2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortByte2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(short row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(short row, byte column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(short row, byte column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(short row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(short row, byte column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(short row, byte column, ShortByteToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortByte2LongTableCursor cursor() {
        ShortByte2LongTableCursor cursor = delegate.cursor();
        return new ShortByte2LongTableCursor() {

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
            public short row() {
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
