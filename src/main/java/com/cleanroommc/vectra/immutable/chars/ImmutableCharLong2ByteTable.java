/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongByteConsumer;
import com.cleanroommc.vectra.api.function.CharLongToByteFunction;
import com.cleanroommc.vectra.api.table.chars.CharLong2ByteTable;
import com.cleanroommc.vectra.api.table.chars.CharLong2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharLong2ByteHashTable;

public final class ImmutableCharLong2ByteTable implements CharLong2ByteTable, Immutable {

    private static final CharLong2ByteTable EMPTY = new ImmutableCharLong2ByteTable(new CharLong2ByteHashTable());

    private final CharLong2ByteTable delegate;

    private ImmutableCharLong2ByteTable(CharLong2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static CharLong2ByteTable of() {
        return EMPTY;
    }

    public static CharLong2ByteTable copyOf(CharLong2ByteTable source) {
        if (source instanceof ImmutableCharLong2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharLong2ByteHashTable copy = new CharLong2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharLong2ByteTable(copy);
    }

    public static CharLong2ByteTable wrap(CharLong2ByteTable target) {
        if (target instanceof ImmutableCharLong2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharLong2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(char row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(char row, long column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(char row, long column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(char row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(char row, long column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(char row, long column, CharLongToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharLong2ByteTableCursor cursor() {
        CharLong2ByteTableCursor cursor = delegate.cursor();
        return new CharLong2ByteTableCursor() {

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
