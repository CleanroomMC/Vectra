/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleShortConsumer;
import com.cleanroommc.vectra.api.function.CharDoubleToShortFunction;
import com.cleanroommc.vectra.api.table.chars.CharDouble2ShortTable;
import com.cleanroommc.vectra.api.table.chars.CharDouble2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharDouble2ShortHashTable;

public final class ImmutableCharDouble2ShortTable implements CharDouble2ShortTable, Immutable {

    private static final CharDouble2ShortTable EMPTY = new ImmutableCharDouble2ShortTable(new CharDouble2ShortHashTable());

    private final CharDouble2ShortTable delegate;

    private ImmutableCharDouble2ShortTable(CharDouble2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static CharDouble2ShortTable of() {
        return EMPTY;
    }

    public static CharDouble2ShortTable copyOf(CharDouble2ShortTable source) {
        if (source instanceof ImmutableCharDouble2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharDouble2ShortHashTable copy = new CharDouble2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableCharDouble2ShortTable(copy);
    }

    public static CharDouble2ShortTable wrap(CharDouble2ShortTable target) {
        if (target instanceof ImmutableCharDouble2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharDouble2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(char row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(char row, double column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(char row, double column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char row, double column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char row, double column, CharDoubleToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public CharDouble2ShortTableCursor cursor() {
        CharDouble2ShortTableCursor cursor = delegate.cursor();
        return new CharDouble2ShortTableCursor() {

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
            public double column() {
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
