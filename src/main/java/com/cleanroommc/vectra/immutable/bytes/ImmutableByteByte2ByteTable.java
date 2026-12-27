/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteBinaryOperator;
import com.cleanroommc.vectra.api.function.ByteByteByteConsumer;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2ByteTable;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteByte2ByteHashTable;

public final class ImmutableByteByte2ByteTable implements ByteByte2ByteTable, Immutable {

    private static final ByteByte2ByteTable EMPTY = new ImmutableByteByte2ByteTable(new ByteByte2ByteHashTable());

    private final ByteByte2ByteTable delegate;

    private ImmutableByteByte2ByteTable(ByteByte2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ByteByte2ByteTable of() {
        return EMPTY;
    }

    public static ByteByte2ByteTable copyOf(ByteByte2ByteTable source) {
        if (source instanceof ImmutableByteByte2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteByte2ByteHashTable copy = new ByteByte2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteByte2ByteTable(copy);
    }

    public static ByteByte2ByteTable wrap(ByteByte2ByteTable target) {
        if (target instanceof ImmutableByteByte2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteByte2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(byte row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(byte row, byte column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(byte row, byte column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte row, byte column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte row, byte column, ByteBinaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteByte2ByteTableCursor cursor() {
        ByteByte2ByteTableCursor cursor = delegate.cursor();
        return new ByteByte2ByteTableCursor() {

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
