/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntShortConsumer;
import com.cleanroommc.vectra.api.function.ByteIntToShortFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2ShortTable;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteInt2ShortHashTable;

public final class ImmutableByteInt2ShortTable implements ByteInt2ShortTable, Immutable {

    private static final ByteInt2ShortTable EMPTY = new ImmutableByteInt2ShortTable(new ByteInt2ShortHashTable());

    private final ByteInt2ShortTable delegate;

    private ImmutableByteInt2ShortTable(ByteInt2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ByteInt2ShortTable of() {
        return EMPTY;
    }

    public static ByteInt2ShortTable copyOf(ByteInt2ShortTable source) {
        if (source instanceof ImmutableByteInt2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteInt2ShortHashTable copy = new ByteInt2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteInt2ShortTable(copy);
    }

    public static ByteInt2ShortTable wrap(ByteInt2ShortTable target) {
        if (target instanceof ImmutableByteInt2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteInt2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(byte row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(byte row, int column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(byte row, int column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte row, int column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte row, int column, ByteIntToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteInt2ShortTableCursor cursor() {
        ByteInt2ShortTableCursor cursor = delegate.cursor();
        return new ByteInt2ShortTableCursor() {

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
