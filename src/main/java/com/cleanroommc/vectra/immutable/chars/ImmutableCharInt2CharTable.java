/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntCharConsumer;
import com.cleanroommc.vectra.api.function.CharIntToCharFunction;
import com.cleanroommc.vectra.api.table.chars.CharInt2CharTable;
import com.cleanroommc.vectra.api.table.chars.CharInt2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharInt2CharHashTable;

public final class ImmutableCharInt2CharTable implements CharInt2CharTable, Immutable {

    private static final CharInt2CharTable EMPTY = new ImmutableCharInt2CharTable(new CharInt2CharHashTable());

    private final CharInt2CharTable delegate;

    private ImmutableCharInt2CharTable(CharInt2CharTable delegate) {
        this.delegate = delegate;
    }

    public static CharInt2CharTable of() {
        return EMPTY;
    }

    public static CharInt2CharTable copyOf(CharInt2CharTable source) {
        if (source instanceof ImmutableCharInt2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharInt2CharHashTable copy = new CharInt2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharInt2CharTable(copy);
    }

    public static CharInt2CharTable wrap(CharInt2CharTable target) {
        if (target instanceof ImmutableCharInt2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharInt2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(char row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(char row, int column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(char row, int column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char row, int column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char row, int column, CharIntToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharInt2CharTableCursor cursor() {
        CharInt2CharTableCursor cursor = delegate.cursor();
        return new CharInt2CharTableCursor() {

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
