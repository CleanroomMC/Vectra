/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongShortConsumer;
import com.cleanroommc.vectra.api.function.CharLongToShortFunction;
import com.cleanroommc.vectra.api.table.chars.CharLong2ShortTable;
import com.cleanroommc.vectra.api.table.chars.CharLong2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharLong2ShortHashTable;

public final class ImmutableCharLong2ShortTable implements CharLong2ShortTable, Immutable {

    private static final CharLong2ShortTable EMPTY = new ImmutableCharLong2ShortTable(new CharLong2ShortHashTable());

    private final CharLong2ShortTable delegate;

    private ImmutableCharLong2ShortTable(CharLong2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static CharLong2ShortTable of() {
        return EMPTY;
    }

    public static CharLong2ShortTable copyOf(CharLong2ShortTable source) {
        if (source instanceof ImmutableCharLong2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharLong2ShortHashTable copy = new CharLong2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharLong2ShortTable(copy);
    }

    public static CharLong2ShortTable wrap(CharLong2ShortTable target) {
        if (target instanceof ImmutableCharLong2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharLong2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(char row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(char row, long column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(char row, long column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char row, long column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char row, long column, CharLongToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharLong2ShortTableCursor cursor() {
        CharLong2ShortTableCursor cursor = delegate.cursor();
        return new CharLong2ShortTableCursor() {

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
