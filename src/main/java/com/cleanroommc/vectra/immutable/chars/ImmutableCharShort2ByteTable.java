/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortByteConsumer;
import com.cleanroommc.vectra.api.function.CharShortToByteFunction;
import com.cleanroommc.vectra.api.table.chars.CharShort2ByteTable;
import com.cleanroommc.vectra.api.table.chars.CharShort2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharShort2ByteHashTable;

public final class ImmutableCharShort2ByteTable implements CharShort2ByteTable, Immutable {

    private static final CharShort2ByteTable EMPTY = new ImmutableCharShort2ByteTable(new CharShort2ByteHashTable());

    private final CharShort2ByteTable delegate;

    private ImmutableCharShort2ByteTable(CharShort2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static CharShort2ByteTable of() {
        return EMPTY;
    }

    public static CharShort2ByteTable copyOf(CharShort2ByteTable source) {
        if (source instanceof ImmutableCharShort2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharShort2ByteHashTable copy = new CharShort2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharShort2ByteTable(copy);
    }

    public static CharShort2ByteTable wrap(CharShort2ByteTable target) {
        if (target instanceof ImmutableCharShort2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharShort2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(char row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(char row, short column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(char row, short column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(char row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(char row, short column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(char row, short column, CharShortToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharShort2ByteTableCursor cursor() {
        CharShort2ByteTableCursor cursor = delegate.cursor();
        return new CharShort2ByteTableCursor() {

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
