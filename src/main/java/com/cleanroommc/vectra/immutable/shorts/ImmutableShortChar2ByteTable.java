/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortCharByteConsumer;
import com.cleanroommc.vectra.api.function.ShortCharToByteFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2ByteTable;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortChar2ByteHashTable;

public final class ImmutableShortChar2ByteTable implements ShortChar2ByteTable, Immutable {

    private static final ShortChar2ByteTable EMPTY = new ImmutableShortChar2ByteTable(new ShortChar2ByteHashTable());

    private final ShortChar2ByteTable delegate;

    private ImmutableShortChar2ByteTable(ShortChar2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static ShortChar2ByteTable of() {
        return EMPTY;
    }

    public static ShortChar2ByteTable copyOf(ShortChar2ByteTable source) {
        if (source instanceof ImmutableShortChar2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortChar2ByteHashTable copy = new ShortChar2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortChar2ByteTable(copy);
    }

    public static ShortChar2ByteTable wrap(ShortChar2ByteTable target) {
        if (target instanceof ImmutableShortChar2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortChar2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(short row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(short row, char column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(short row, char column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(short row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(short row, char column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(short row, char column, ShortCharToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortChar2ByteTableCursor cursor() {
        ShortChar2ByteTableCursor cursor = delegate.cursor();
        return new ShortChar2ByteTableCursor() {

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
