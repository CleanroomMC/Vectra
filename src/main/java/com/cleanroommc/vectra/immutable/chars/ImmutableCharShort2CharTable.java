/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortCharConsumer;
import com.cleanroommc.vectra.api.function.CharShortToCharFunction;
import com.cleanroommc.vectra.api.table.chars.CharShort2CharTable;
import com.cleanroommc.vectra.api.table.chars.CharShort2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharShort2CharHashTable;

public final class ImmutableCharShort2CharTable implements CharShort2CharTable, Immutable {

    private static final CharShort2CharTable EMPTY = new ImmutableCharShort2CharTable(new CharShort2CharHashTable());

    private final CharShort2CharTable delegate;

    private ImmutableCharShort2CharTable(CharShort2CharTable delegate) {
        this.delegate = delegate;
    }

    public static CharShort2CharTable of() {
        return EMPTY;
    }

    public static CharShort2CharTable copyOf(CharShort2CharTable source) {
        if (source instanceof ImmutableCharShort2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharShort2CharHashTable copy = new CharShort2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharShort2CharTable(copy);
    }

    public static CharShort2CharTable wrap(CharShort2CharTable target) {
        if (target instanceof ImmutableCharShort2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharShort2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(char row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(char row, short column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(char row, short column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char row, short column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char row, short column, CharShortToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharShort2CharTableCursor cursor() {
        CharShort2CharTableCursor cursor = delegate.cursor();
        return new CharShort2CharTableCursor() {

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
