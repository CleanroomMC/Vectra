/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortShortByteConsumer;
import com.cleanroommc.vectra.api.function.ShortShortToByteFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2ByteTable;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortShort2ByteHashTable;

public final class ImmutableShortShort2ByteTable implements ShortShort2ByteTable, Immutable {

    private static final ShortShort2ByteTable EMPTY = new ImmutableShortShort2ByteTable(new ShortShort2ByteHashTable());

    private final ShortShort2ByteTable delegate;

    private ImmutableShortShort2ByteTable(ShortShort2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ShortShort2ByteTable of() {
        return EMPTY;
    }

    public static ShortShort2ByteTable copyOf(ShortShort2ByteTable source) {
        if (source instanceof ImmutableShortShort2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortShort2ByteHashTable copy = new ShortShort2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortShort2ByteTable(copy);
    }

    public static ShortShort2ByteTable wrap(ShortShort2ByteTable target) {
        if (target instanceof ImmutableShortShort2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortShort2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(short row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(short row, short column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(short row, short column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(short row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(short row, short column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(short row, short column, ShortShortToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortShort2ByteTableCursor cursor() {
        ShortShort2ByteTableCursor cursor = delegate.cursor();
        return new ShortShort2ByteTableCursor() {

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
