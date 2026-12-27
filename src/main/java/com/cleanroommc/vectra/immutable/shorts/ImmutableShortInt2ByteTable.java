/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortIntByteConsumer;
import com.cleanroommc.vectra.api.function.ShortIntToByteFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2ByteTable;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortInt2ByteHashTable;

public final class ImmutableShortInt2ByteTable implements ShortInt2ByteTable, Immutable {

    private static final ShortInt2ByteTable EMPTY = new ImmutableShortInt2ByteTable(new ShortInt2ByteHashTable());

    private final ShortInt2ByteTable delegate;

    private ImmutableShortInt2ByteTable(ShortInt2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ShortInt2ByteTable of() {
        return EMPTY;
    }

    public static ShortInt2ByteTable copyOf(ShortInt2ByteTable source) {
        if (source instanceof ImmutableShortInt2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortInt2ByteHashTable copy = new ShortInt2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortInt2ByteTable(copy);
    }

    public static ShortInt2ByteTable wrap(ShortInt2ByteTable target) {
        if (target instanceof ImmutableShortInt2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortInt2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(short row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(short row, int column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(short row, int column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(short row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(short row, int column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(short row, int column, ShortIntToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortInt2ByteTableCursor cursor() {
        ShortInt2ByteTableCursor cursor = delegate.cursor();
        return new ShortInt2ByteTableCursor() {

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
