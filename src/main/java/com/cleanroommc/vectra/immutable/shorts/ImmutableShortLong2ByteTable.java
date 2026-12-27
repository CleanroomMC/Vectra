/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongByteConsumer;
import com.cleanroommc.vectra.api.function.ShortLongToByteFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2ByteTable;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortLong2ByteHashTable;

public final class ImmutableShortLong2ByteTable implements ShortLong2ByteTable, Immutable {

    private static final ShortLong2ByteTable EMPTY = new ImmutableShortLong2ByteTable(new ShortLong2ByteHashTable());

    private final ShortLong2ByteTable delegate;

    private ImmutableShortLong2ByteTable(ShortLong2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ShortLong2ByteTable of() {
        return EMPTY;
    }

    public static ShortLong2ByteTable copyOf(ShortLong2ByteTable source) {
        if (source instanceof ImmutableShortLong2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortLong2ByteHashTable copy = new ShortLong2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortLong2ByteTable(copy);
    }

    public static ShortLong2ByteTable wrap(ShortLong2ByteTable target) {
        if (target instanceof ImmutableShortLong2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortLong2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(short row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(short row, long column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(short row, long column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(short row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(short row, long column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(short row, long column, ShortLongToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortLong2ByteTableCursor cursor() {
        ShortLong2ByteTableCursor cursor = delegate.cursor();
        return new ShortLong2ByteTableCursor() {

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
            public short row() {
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
