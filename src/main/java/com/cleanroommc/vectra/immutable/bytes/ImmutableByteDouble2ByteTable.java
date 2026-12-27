/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteDoubleByteConsumer;
import com.cleanroommc.vectra.api.function.ByteDoubleToByteFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2ByteTable;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteDouble2ByteHashTable;

public final class ImmutableByteDouble2ByteTable implements ByteDouble2ByteTable, Immutable {

    private static final ByteDouble2ByteTable EMPTY = new ImmutableByteDouble2ByteTable(new ByteDouble2ByteHashTable());

    private final ByteDouble2ByteTable delegate;

    private ImmutableByteDouble2ByteTable(ByteDouble2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ByteDouble2ByteTable of() {
        return EMPTY;
    }

    public static ByteDouble2ByteTable copyOf(ByteDouble2ByteTable source) {
        if (source instanceof ImmutableByteDouble2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteDouble2ByteHashTable copy = new ByteDouble2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteDouble2ByteTable(copy);
    }

    public static ByteDouble2ByteTable wrap(ByteDouble2ByteTable target) {
        if (target instanceof ImmutableByteDouble2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteDouble2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(byte row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(byte row, double column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(byte row, double column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(byte row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(byte row, double column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(byte row, double column, ByteDoubleToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteDouble2ByteTableCursor cursor() {
        ByteDouble2ByteTableCursor cursor = delegate.cursor();
        return new ByteDouble2ByteTableCursor() {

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
            public double column() {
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
