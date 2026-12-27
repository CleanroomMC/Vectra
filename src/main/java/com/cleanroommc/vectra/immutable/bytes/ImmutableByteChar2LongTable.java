/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharLongConsumer;
import com.cleanroommc.vectra.api.function.ByteCharToLongFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2LongTable;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteChar2LongHashTable;

public final class ImmutableByteChar2LongTable implements ByteChar2LongTable, Immutable {

    private static final ByteChar2LongTable EMPTY = new ImmutableByteChar2LongTable(new ByteChar2LongHashTable());

    private final ByteChar2LongTable delegate;

    private ImmutableByteChar2LongTable(ByteChar2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ByteChar2LongTable of() {
        return EMPTY;
    }

    public static ByteChar2LongTable copyOf(ByteChar2LongTable source) {
        if (source instanceof ImmutableByteChar2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteChar2LongHashTable copy = new ByteChar2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteChar2LongTable(copy);
    }

    public static ByteChar2LongTable wrap(ByteChar2LongTable target) {
        if (target instanceof ImmutableByteChar2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteChar2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(byte row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(byte row, char column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(byte row, char column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(byte row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(byte row, char column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(byte row, char column, ByteCharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteChar2LongTableCursor cursor() {
        ByteChar2LongTableCursor cursor = delegate.cursor();
        return new ByteChar2LongTableCursor() {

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
