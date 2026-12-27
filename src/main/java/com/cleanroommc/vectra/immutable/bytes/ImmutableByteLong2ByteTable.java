/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteLongByteConsumer;
import com.cleanroommc.vectra.api.function.ByteLongToByteFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2ByteTable;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteLong2ByteHashTable;

public final class ImmutableByteLong2ByteTable implements ByteLong2ByteTable, Immutable {

    private static final ByteLong2ByteTable EMPTY = new ImmutableByteLong2ByteTable(new ByteLong2ByteHashTable());

    private final ByteLong2ByteTable delegate;

    private ImmutableByteLong2ByteTable(ByteLong2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ByteLong2ByteTable of() {
        return EMPTY;
    }

    public static ByteLong2ByteTable copyOf(ByteLong2ByteTable source) {
        if (source instanceof ImmutableByteLong2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteLong2ByteHashTable copy = new ByteLong2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteLong2ByteTable(copy);
    }

    public static ByteLong2ByteTable wrap(ByteLong2ByteTable target) {
        if (target instanceof ImmutableByteLong2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteLong2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(byte row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(byte row, long column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(byte row, long column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte row, long column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte row, long column, ByteLongToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteLong2ByteTableCursor cursor() {
        ByteLong2ByteTableCursor cursor = delegate.cursor();
        return new ByteLong2ByteTableCursor() {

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
            public long column() {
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
