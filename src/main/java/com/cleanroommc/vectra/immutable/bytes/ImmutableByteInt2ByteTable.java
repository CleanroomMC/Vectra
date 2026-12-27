/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntByteConsumer;
import com.cleanroommc.vectra.api.function.ByteIntToByteFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2ByteTable;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteInt2ByteHashTable;

public final class ImmutableByteInt2ByteTable implements ByteInt2ByteTable, Immutable {

    private static final ByteInt2ByteTable EMPTY = new ImmutableByteInt2ByteTable(new ByteInt2ByteHashTable());

    private final ByteInt2ByteTable delegate;

    private ImmutableByteInt2ByteTable(ByteInt2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ByteInt2ByteTable of() {
        return EMPTY;
    }

    public static ByteInt2ByteTable copyOf(ByteInt2ByteTable source) {
        if (source instanceof ImmutableByteInt2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteInt2ByteHashTable copy = new ByteInt2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteInt2ByteTable(copy);
    }

    public static ByteInt2ByteTable wrap(ByteInt2ByteTable target) {
        if (target instanceof ImmutableByteInt2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteInt2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(byte row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(byte row, int column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(byte row, int column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte row, int column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte row, int column, ByteIntToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteInt2ByteTableCursor cursor() {
        ByteInt2ByteTableCursor cursor = delegate.cursor();
        return new ByteInt2ByteTableCursor() {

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
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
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
