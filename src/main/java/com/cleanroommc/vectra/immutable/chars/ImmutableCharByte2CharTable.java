/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharByteCharConsumer;
import com.cleanroommc.vectra.api.function.CharByteToCharFunction;
import com.cleanroommc.vectra.api.table.chars.CharByte2CharTable;
import com.cleanroommc.vectra.api.table.chars.CharByte2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharByte2CharHashTable;

public final class ImmutableCharByte2CharTable implements CharByte2CharTable, Immutable {

    private static final CharByte2CharTable EMPTY = new ImmutableCharByte2CharTable(new CharByte2CharHashTable());

    private final CharByte2CharTable delegate;

    private ImmutableCharByte2CharTable(CharByte2CharTable delegate) {
        this.delegate = delegate;
    }

    public static CharByte2CharTable of() {
        return EMPTY;
    }

    public static CharByte2CharTable copyOf(CharByte2CharTable source) {
        if (source instanceof ImmutableCharByte2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharByte2CharHashTable copy = new CharByte2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharByte2CharTable(copy);
    }

    public static CharByte2CharTable wrap(CharByte2CharTable target) {
        if (target instanceof ImmutableCharByte2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharByte2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(char row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(char row, byte column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(char row, byte column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char row, byte column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char row, byte column, CharByteToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharByte2CharTableCursor cursor() {
        CharByte2CharTableCursor cursor = delegate.cursor();
        return new CharByte2CharTableCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
