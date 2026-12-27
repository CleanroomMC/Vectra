/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharByteConsumer;
import com.cleanroommc.vectra.api.function.ByteCharToByteFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2ByteTable;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteChar2ByteHashTable;

public final class ImmutableByteChar2ByteTable implements ByteChar2ByteTable, Immutable {

    private static final ByteChar2ByteTable EMPTY = new ImmutableByteChar2ByteTable(new ByteChar2ByteHashTable());

    private final ByteChar2ByteTable delegate;

    private ImmutableByteChar2ByteTable(ByteChar2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ByteChar2ByteTable of() {
        return EMPTY;
    }

    public static ByteChar2ByteTable copyOf(ByteChar2ByteTable source) {
        if (source instanceof ImmutableByteChar2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteChar2ByteHashTable copy = new ByteChar2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteChar2ByteTable(copy);
    }

    public static ByteChar2ByteTable wrap(ByteChar2ByteTable target) {
        if (target instanceof ImmutableByteChar2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteChar2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(byte row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(byte row, char column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(byte row, char column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte row, char column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte row, char column, ByteCharToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteChar2ByteTableCursor cursor() {
        ByteChar2ByteTableCursor cursor = delegate.cursor();
        return new ByteChar2ByteTableCursor() {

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
