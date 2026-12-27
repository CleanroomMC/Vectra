/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortShortConsumer;
import com.cleanroommc.vectra.api.function.ByteShortToShortFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2ShortTable;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteShort2ShortHashTable;

public final class ImmutableByteShort2ShortTable implements ByteShort2ShortTable, Immutable {

    private static final ByteShort2ShortTable EMPTY = new ImmutableByteShort2ShortTable(new ByteShort2ShortHashTable());

    private final ByteShort2ShortTable delegate;

    private ImmutableByteShort2ShortTable(ByteShort2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ByteShort2ShortTable of() {
        return EMPTY;
    }

    public static ByteShort2ShortTable copyOf(ByteShort2ShortTable source) {
        if (source instanceof ImmutableByteShort2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteShort2ShortHashTable copy = new ByteShort2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteShort2ShortTable(copy);
    }

    public static ByteShort2ShortTable wrap(ByteShort2ShortTable target) {
        if (target instanceof ImmutableByteShort2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteShort2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(byte row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(byte row, short column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(byte row, short column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte row, short column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte row, short column, ByteShortToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteShort2ShortTableCursor cursor() {
        ByteShort2ShortTableCursor cursor = delegate.cursor();
        return new ByteShort2ShortTableCursor() {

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
