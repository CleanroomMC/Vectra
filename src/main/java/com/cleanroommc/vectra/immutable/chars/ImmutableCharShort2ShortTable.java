/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortShortConsumer;
import com.cleanroommc.vectra.api.function.CharShortToShortFunction;
import com.cleanroommc.vectra.api.table.chars.CharShort2ShortTable;
import com.cleanroommc.vectra.api.table.chars.CharShort2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharShort2ShortHashTable;

public final class ImmutableCharShort2ShortTable implements CharShort2ShortTable, Immutable {

    private static final CharShort2ShortTable EMPTY = new ImmutableCharShort2ShortTable(new CharShort2ShortHashTable());

    private final CharShort2ShortTable delegate;

    private ImmutableCharShort2ShortTable(CharShort2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static CharShort2ShortTable of() {
        return EMPTY;
    }

    public static CharShort2ShortTable copyOf(CharShort2ShortTable source) {
        if (source instanceof ImmutableCharShort2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharShort2ShortHashTable copy = new CharShort2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharShort2ShortTable(copy);
    }

    public static CharShort2ShortTable wrap(CharShort2ShortTable target) {
        if (target instanceof ImmutableCharShort2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharShort2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(char row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(char row, short column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(char row, short column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char row, short column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char row, short column, CharShortToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharShort2ShortTableCursor cursor() {
        CharShort2ShortTableCursor cursor = delegate.cursor();
        return new CharShort2ShortTableCursor() {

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
