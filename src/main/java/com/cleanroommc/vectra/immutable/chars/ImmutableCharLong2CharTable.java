/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongCharConsumer;
import com.cleanroommc.vectra.api.function.CharLongToCharFunction;
import com.cleanroommc.vectra.api.table.chars.CharLong2CharTable;
import com.cleanroommc.vectra.api.table.chars.CharLong2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharLong2CharHashTable;

public final class ImmutableCharLong2CharTable implements CharLong2CharTable, Immutable {

    private static final CharLong2CharTable EMPTY = new ImmutableCharLong2CharTable(new CharLong2CharHashTable());

    private final CharLong2CharTable delegate;

    private ImmutableCharLong2CharTable(CharLong2CharTable delegate) {
        this.delegate = delegate;
    }

    public static CharLong2CharTable of() {
        return EMPTY;
    }

    public static CharLong2CharTable copyOf(CharLong2CharTable source) {
        if (source instanceof ImmutableCharLong2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharLong2CharHashTable copy = new CharLong2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharLong2CharTable(copy);
    }

    public static CharLong2CharTable wrap(CharLong2CharTable target) {
        if (target instanceof ImmutableCharLong2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharLong2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(char row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(char row, long column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(char row, long column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char row, long column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char row, long column, CharLongToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharLong2CharTableCursor cursor() {
        CharLong2CharTableCursor cursor = delegate.cursor();
        return new CharLong2CharTableCursor() {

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
