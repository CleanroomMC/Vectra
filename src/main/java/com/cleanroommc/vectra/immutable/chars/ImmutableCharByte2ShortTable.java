/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharByteShortConsumer;
import com.cleanroommc.vectra.api.function.CharByteToShortFunction;
import com.cleanroommc.vectra.api.table.chars.CharByte2ShortTable;
import com.cleanroommc.vectra.api.table.chars.CharByte2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharByte2ShortHashTable;

public final class ImmutableCharByte2ShortTable implements CharByte2ShortTable, Immutable {

    private static final CharByte2ShortTable EMPTY = new ImmutableCharByte2ShortTable(new CharByte2ShortHashTable());

    private final CharByte2ShortTable delegate;

    private ImmutableCharByte2ShortTable(CharByte2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static CharByte2ShortTable of() {
        return EMPTY;
    }

    public static CharByte2ShortTable copyOf(CharByte2ShortTable source) {
        if (source instanceof ImmutableCharByte2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharByte2ShortHashTable copy = new CharByte2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharByte2ShortTable(copy);
    }

    public static CharByte2ShortTable wrap(CharByte2ShortTable target) {
        if (target instanceof ImmutableCharByte2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharByte2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(char row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(char row, byte column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(char row, byte column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char row, byte column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char row, byte column, CharByteToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharByte2ShortTableCursor cursor() {
        CharByte2ShortTableCursor cursor = delegate.cursor();
        return new CharByte2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
