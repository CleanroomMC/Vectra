/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntByteConsumer;
import com.cleanroommc.vectra.api.function.CharIntToByteFunction;
import com.cleanroommc.vectra.api.table.chars.CharInt2ByteTable;
import com.cleanroommc.vectra.api.table.chars.CharInt2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharInt2ByteHashTable;

public final class ImmutableCharInt2ByteTable implements CharInt2ByteTable, Immutable {

    private static final CharInt2ByteTable EMPTY = new ImmutableCharInt2ByteTable(new CharInt2ByteHashTable());

    private final CharInt2ByteTable delegate;

    private ImmutableCharInt2ByteTable(CharInt2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static CharInt2ByteTable of() {
        return EMPTY;
    }

    public static CharInt2ByteTable copyOf(CharInt2ByteTable source) {
        if (source instanceof ImmutableCharInt2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharInt2ByteHashTable copy = new CharInt2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharInt2ByteTable(copy);
    }

    public static CharInt2ByteTable wrap(CharInt2ByteTable target) {
        if (target instanceof ImmutableCharInt2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharInt2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(char row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(char row, int column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(char row, int column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(char row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(char row, int column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(char row, int column, CharIntToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharInt2ByteTableCursor cursor() {
        CharInt2ByteTableCursor cursor = delegate.cursor();
        return new CharInt2ByteTableCursor() {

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
            public char row() {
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
