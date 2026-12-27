/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharFloatShortConsumer;
import com.cleanroommc.vectra.api.function.CharFloatToShortFunction;
import com.cleanroommc.vectra.api.table.chars.CharFloat2ShortTable;
import com.cleanroommc.vectra.api.table.chars.CharFloat2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharFloat2ShortHashTable;

public final class ImmutableCharFloat2ShortTable implements CharFloat2ShortTable, Immutable {

    private static final CharFloat2ShortTable EMPTY = new ImmutableCharFloat2ShortTable(new CharFloat2ShortHashTable());

    private final CharFloat2ShortTable delegate;

    private ImmutableCharFloat2ShortTable(CharFloat2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static CharFloat2ShortTable of() {
        return EMPTY;
    }

    public static CharFloat2ShortTable copyOf(CharFloat2ShortTable source) {
        if (source instanceof ImmutableCharFloat2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharFloat2ShortHashTable copy = new CharFloat2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharFloat2ShortTable(copy);
    }

    public static CharFloat2ShortTable wrap(CharFloat2ShortTable target) {
        if (target instanceof ImmutableCharFloat2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharFloat2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(char row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(char row, float column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(char row, float column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char row, float column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char row, float column, CharFloatToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharFloatShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharFloat2ShortTableCursor cursor() {
        CharFloat2ShortTableCursor cursor = delegate.cursor();
        return new CharFloat2ShortTableCursor() {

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
            public float column() {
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
