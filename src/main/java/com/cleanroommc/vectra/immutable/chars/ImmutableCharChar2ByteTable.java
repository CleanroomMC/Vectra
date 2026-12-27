/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharCharByteConsumer;
import com.cleanroommc.vectra.api.function.CharCharToByteFunction;
import com.cleanroommc.vectra.api.table.chars.CharChar2ByteTable;
import com.cleanroommc.vectra.api.table.chars.CharChar2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharChar2ByteHashTable;

public final class ImmutableCharChar2ByteTable implements CharChar2ByteTable, Immutable {

    private static final CharChar2ByteTable EMPTY = new ImmutableCharChar2ByteTable(new CharChar2ByteHashTable());

    private final CharChar2ByteTable delegate;

    private ImmutableCharChar2ByteTable(CharChar2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static CharChar2ByteTable of() {
        return EMPTY;
    }

    public static CharChar2ByteTable copyOf(CharChar2ByteTable source) {
        if (source instanceof ImmutableCharChar2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharChar2ByteHashTable copy = new CharChar2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharChar2ByteTable(copy);
    }

    public static CharChar2ByteTable wrap(CharChar2ByteTable target) {
        if (target instanceof ImmutableCharChar2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharChar2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(char row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(char row, char column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(char row, char column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(char row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(char row, char column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(char row, char column, CharCharToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharChar2ByteTableCursor cursor() {
        CharChar2ByteTableCursor cursor = delegate.cursor();
        return new CharChar2ByteTableCursor() {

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
