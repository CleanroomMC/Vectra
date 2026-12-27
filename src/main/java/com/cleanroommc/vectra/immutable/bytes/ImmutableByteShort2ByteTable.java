/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortByteConsumer;
import com.cleanroommc.vectra.api.function.ByteShortToByteFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2ByteTable;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteShort2ByteHashTable;

public final class ImmutableByteShort2ByteTable implements ByteShort2ByteTable, Immutable {

    private static final ByteShort2ByteTable EMPTY = new ImmutableByteShort2ByteTable(new ByteShort2ByteHashTable());

    private final ByteShort2ByteTable delegate;

    private ImmutableByteShort2ByteTable(ByteShort2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ByteShort2ByteTable of() {
        return EMPTY;
    }

    public static ByteShort2ByteTable copyOf(ByteShort2ByteTable source) {
        if (source instanceof ImmutableByteShort2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteShort2ByteHashTable copy = new ByteShort2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteShort2ByteTable(copy);
    }

    public static ByteShort2ByteTable wrap(ByteShort2ByteTable target) {
        if (target instanceof ImmutableByteShort2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteShort2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(byte row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(byte row, short column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(byte row, short column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte row, short column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte row, short column, ByteShortToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteShort2ByteTableCursor cursor() {
        ByteShort2ByteTableCursor cursor = delegate.cursor();
        return new ByteShort2ByteTableCursor() {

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
