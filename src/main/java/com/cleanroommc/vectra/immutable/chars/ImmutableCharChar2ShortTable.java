/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharCharShortConsumer;
import com.cleanroommc.vectra.api.function.CharCharToShortFunction;
import com.cleanroommc.vectra.api.table.chars.CharChar2ShortTable;
import com.cleanroommc.vectra.api.table.chars.CharChar2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharChar2ShortHashTable;

public final class ImmutableCharChar2ShortTable implements CharChar2ShortTable, Immutable {

    private static final CharChar2ShortTable EMPTY = new ImmutableCharChar2ShortTable(new CharChar2ShortHashTable());

    private final CharChar2ShortTable delegate;

    private ImmutableCharChar2ShortTable(CharChar2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static CharChar2ShortTable of() {
        return EMPTY;
    }

    public static CharChar2ShortTable copyOf(CharChar2ShortTable source) {
        if (source instanceof ImmutableCharChar2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharChar2ShortHashTable copy = new CharChar2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharChar2ShortTable(copy);
    }

    public static CharChar2ShortTable wrap(CharChar2ShortTable target) {
        if (target instanceof ImmutableCharChar2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharChar2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(char row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(char row, char column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(char row, char column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char row, char column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char row, char column, CharCharToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharChar2ShortTableCursor cursor() {
        CharChar2ShortTableCursor cursor = delegate.cursor();
        return new CharChar2ShortTableCursor() {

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
