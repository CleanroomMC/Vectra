/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharByteByteConsumer;
import com.cleanroommc.vectra.api.function.CharByteToByteFunction;
import com.cleanroommc.vectra.api.table.chars.CharByte2ByteTable;
import com.cleanroommc.vectra.api.table.chars.CharByte2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharByte2ByteHashTable;

public final class ImmutableCharByte2ByteTable implements CharByte2ByteTable, Immutable {

    private static final CharByte2ByteTable EMPTY = new ImmutableCharByte2ByteTable(new CharByte2ByteHashTable());

    private final CharByte2ByteTable delegate;

    private ImmutableCharByte2ByteTable(CharByte2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static CharByte2ByteTable of() {
        return EMPTY;
    }

    public static CharByte2ByteTable copyOf(CharByte2ByteTable source) {
        if (source instanceof ImmutableCharByte2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharByte2ByteHashTable copy = new CharByte2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharByte2ByteTable(copy);
    }

    public static CharByte2ByteTable wrap(CharByte2ByteTable target) {
        if (target instanceof ImmutableCharByte2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharByte2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(char row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(char row, byte column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(char row, byte column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(char row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(char row, byte column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(char row, byte column, CharByteToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharByte2ByteTableCursor cursor() {
        CharByte2ByteTableCursor cursor = delegate.cursor();
        return new CharByte2ByteTableCursor() {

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
