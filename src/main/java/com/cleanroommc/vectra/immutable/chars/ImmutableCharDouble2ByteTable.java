/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleByteConsumer;
import com.cleanroommc.vectra.api.function.CharDoubleToByteFunction;
import com.cleanroommc.vectra.api.table.chars.CharDouble2ByteTable;
import com.cleanroommc.vectra.api.table.chars.CharDouble2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharDouble2ByteHashTable;

public final class ImmutableCharDouble2ByteTable implements CharDouble2ByteTable, Immutable {

    private static final CharDouble2ByteTable EMPTY = new ImmutableCharDouble2ByteTable(new CharDouble2ByteHashTable());

    private final CharDouble2ByteTable delegate;

    private ImmutableCharDouble2ByteTable(CharDouble2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static CharDouble2ByteTable of() {
        return EMPTY;
    }

    public static CharDouble2ByteTable copyOf(CharDouble2ByteTable source) {
        if (source instanceof ImmutableCharDouble2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharDouble2ByteHashTable copy = new CharDouble2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharDouble2ByteTable(copy);
    }

    public static CharDouble2ByteTable wrap(CharDouble2ByteTable target) {
        if (target instanceof ImmutableCharDouble2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharDouble2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(char row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(char row, double column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(char row, double column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(char row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(char row, double column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(char row, double column, CharDoubleToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharDouble2ByteTableCursor cursor() {
        CharDouble2ByteTableCursor cursor = delegate.cursor();
        return new CharDouble2ByteTableCursor() {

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
            public double column() {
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
