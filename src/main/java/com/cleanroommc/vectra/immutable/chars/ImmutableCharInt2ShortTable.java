/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntShortConsumer;
import com.cleanroommc.vectra.api.function.CharIntToShortFunction;
import com.cleanroommc.vectra.api.table.chars.CharInt2ShortTable;
import com.cleanroommc.vectra.api.table.chars.CharInt2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharInt2ShortHashTable;

public final class ImmutableCharInt2ShortTable implements CharInt2ShortTable, Immutable {

    private static final CharInt2ShortTable EMPTY = new ImmutableCharInt2ShortTable(new CharInt2ShortHashTable());

    private final CharInt2ShortTable delegate;

    private ImmutableCharInt2ShortTable(CharInt2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static CharInt2ShortTable of() {
        return EMPTY;
    }

    public static CharInt2ShortTable copyOf(CharInt2ShortTable source) {
        if (source instanceof ImmutableCharInt2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharInt2ShortHashTable copy = new CharInt2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharInt2ShortTable(copy);
    }

    public static CharInt2ShortTable wrap(CharInt2ShortTable target) {
        if (target instanceof ImmutableCharInt2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharInt2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(char row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(char row, int column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(char row, int column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char row, int column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char row, int column, CharIntToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharInt2ShortTableCursor cursor() {
        CharInt2ShortTableCursor cursor = delegate.cursor();
        return new CharInt2ShortTableCursor() {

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
