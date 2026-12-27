/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharFloatByteConsumer;
import com.cleanroommc.vectra.api.function.CharFloatToByteFunction;
import com.cleanroommc.vectra.api.table.chars.CharFloat2ByteTable;
import com.cleanroommc.vectra.api.table.chars.CharFloat2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharFloat2ByteHashTable;

public final class ImmutableCharFloat2ByteTable implements CharFloat2ByteTable, Immutable {

    private static final CharFloat2ByteTable EMPTY = new ImmutableCharFloat2ByteTable(new CharFloat2ByteHashTable());

    private final CharFloat2ByteTable delegate;

    private ImmutableCharFloat2ByteTable(CharFloat2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static CharFloat2ByteTable of() {
        return EMPTY;
    }

    public static CharFloat2ByteTable copyOf(CharFloat2ByteTable source) {
        if (source instanceof ImmutableCharFloat2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharFloat2ByteHashTable copy = new CharFloat2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharFloat2ByteTable(copy);
    }

    public static CharFloat2ByteTable wrap(CharFloat2ByteTable target) {
        if (target instanceof ImmutableCharFloat2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharFloat2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(char row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(char row, float column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(char row, float column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(char row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(char row, float column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(char row, float column, CharFloatToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharFloatByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharFloat2ByteTableCursor cursor() {
        CharFloat2ByteTableCursor cursor = delegate.cursor();
        return new CharFloat2ByteTableCursor() {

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
            public float column() {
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
