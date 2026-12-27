/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteByteShortConsumer;
import com.cleanroommc.vectra.api.function.ByteByteToShortFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2ShortTable;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteByte2ShortHashTable;

public final class ImmutableByteByte2ShortTable implements ByteByte2ShortTable, Immutable {

    private static final ByteByte2ShortTable EMPTY = new ImmutableByteByte2ShortTable(new ByteByte2ShortHashTable());

    private final ByteByte2ShortTable delegate;

    private ImmutableByteByte2ShortTable(ByteByte2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ByteByte2ShortTable of() {
        return EMPTY;
    }

    public static ByteByte2ShortTable copyOf(ByteByte2ShortTable source) {
        if (source instanceof ImmutableByteByte2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteByte2ShortHashTable copy = new ByteByte2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteByte2ShortTable(copy);
    }

    public static ByteByte2ShortTable wrap(ByteByte2ShortTable target) {
        if (target instanceof ImmutableByteByte2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteByte2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(byte row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(byte row, byte column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(byte row, byte column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte row, byte column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte row, byte column, ByteByteToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteByte2ShortTableCursor cursor() {
        ByteByte2ShortTableCursor cursor = delegate.cursor();
        return new ByteByte2ShortTableCursor() {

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
