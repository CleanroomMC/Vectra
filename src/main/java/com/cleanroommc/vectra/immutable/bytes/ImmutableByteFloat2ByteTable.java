/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatByteConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatToByteFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2ByteTable;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteFloat2ByteHashTable;

public final class ImmutableByteFloat2ByteTable implements ByteFloat2ByteTable, Immutable {

    private static final ByteFloat2ByteTable EMPTY = new ImmutableByteFloat2ByteTable(new ByteFloat2ByteHashTable());

    private final ByteFloat2ByteTable delegate;

    private ImmutableByteFloat2ByteTable(ByteFloat2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ByteFloat2ByteTable of() {
        return EMPTY;
    }

    public static ByteFloat2ByteTable copyOf(ByteFloat2ByteTable source) {
        if (source instanceof ImmutableByteFloat2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteFloat2ByteHashTable copy = new ByteFloat2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteFloat2ByteTable(copy);
    }

    public static ByteFloat2ByteTable wrap(ByteFloat2ByteTable target) {
        if (target instanceof ImmutableByteFloat2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteFloat2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(byte row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(byte row, float column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(byte row, float column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte row, float column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte row, float column, ByteFloatToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteFloat2ByteTableCursor cursor() {
        ByteFloat2ByteTableCursor cursor = delegate.cursor();
        return new ByteFloat2ByteTableCursor() {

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
            public float column() {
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
