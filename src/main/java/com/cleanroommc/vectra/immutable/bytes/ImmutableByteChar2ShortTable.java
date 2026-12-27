/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharShortConsumer;
import com.cleanroommc.vectra.api.function.ByteCharToShortFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2ShortTable;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteChar2ShortHashTable;

public final class ImmutableByteChar2ShortTable implements ByteChar2ShortTable, Immutable {

    private static final ByteChar2ShortTable EMPTY = new ImmutableByteChar2ShortTable(new ByteChar2ShortHashTable());

    private final ByteChar2ShortTable delegate;

    private ImmutableByteChar2ShortTable(ByteChar2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ByteChar2ShortTable of() {
        return EMPTY;
    }

    public static ByteChar2ShortTable copyOf(ByteChar2ShortTable source) {
        if (source instanceof ImmutableByteChar2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteChar2ShortHashTable copy = new ByteChar2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteChar2ShortTable(copy);
    }

    public static ByteChar2ShortTable wrap(ByteChar2ShortTable target) {
        if (target instanceof ImmutableByteChar2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteChar2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(byte row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(byte row, char column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(byte row, char column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(byte row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(byte row, char column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(byte row, char column, ByteCharToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteChar2ShortTableCursor cursor() {
        ByteChar2ShortTableCursor cursor = delegate.cursor();
        return new ByteChar2ShortTableCursor() {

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
            public char column() {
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
