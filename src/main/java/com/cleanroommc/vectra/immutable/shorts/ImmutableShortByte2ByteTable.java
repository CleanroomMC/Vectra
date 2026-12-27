/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortByteByteConsumer;
import com.cleanroommc.vectra.api.function.ShortByteToByteFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2ByteTable;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortByte2ByteHashTable;

public final class ImmutableShortByte2ByteTable implements ShortByte2ByteTable, Immutable {

    private static final ShortByte2ByteTable EMPTY = new ImmutableShortByte2ByteTable(new ShortByte2ByteHashTable());

    private final ShortByte2ByteTable delegate;

    private ImmutableShortByte2ByteTable(ShortByte2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ShortByte2ByteTable of() {
        return EMPTY;
    }

    public static ShortByte2ByteTable copyOf(ShortByte2ByteTable source) {
        if (source instanceof ImmutableShortByte2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortByte2ByteHashTable copy = new ShortByte2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortByte2ByteTable(copy);
    }

    public static ShortByte2ByteTable wrap(ShortByte2ByteTable target) {
        if (target instanceof ImmutableShortByte2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortByte2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(short row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(short row, byte column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(short row, byte column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(short row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(short row, byte column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(short row, byte column, ShortByteToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortByte2ByteTableCursor cursor() {
        ShortByte2ByteTableCursor cursor = delegate.cursor();
        return new ShortByte2ByteTableCursor() {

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
