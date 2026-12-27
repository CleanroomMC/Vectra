/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntCharShortConsumer;
import com.cleanroommc.vectra.api.function.IntCharToShortFunction;
import com.cleanroommc.vectra.api.table.ints.IntChar2ShortTable;
import com.cleanroommc.vectra.api.table.ints.IntChar2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntChar2ShortHashTable;

public final class ImmutableIntChar2ShortTable implements IntChar2ShortTable, Immutable {

    private static final IntChar2ShortTable EMPTY = new ImmutableIntChar2ShortTable(new IntChar2ShortHashTable());

    private final IntChar2ShortTable delegate;

    private ImmutableIntChar2ShortTable(IntChar2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static IntChar2ShortTable of() {
        return EMPTY;
    }

    public static IntChar2ShortTable copyOf(IntChar2ShortTable source) {
        if (source instanceof ImmutableIntChar2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntChar2ShortHashTable copy = new IntChar2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntChar2ShortTable(copy);
    }

    public static IntChar2ShortTable wrap(IntChar2ShortTable target) {
        if (target instanceof ImmutableIntChar2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntChar2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(int row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(int row, char column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(int row, char column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int row, char column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int row, char column, IntCharToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntChar2ShortTableCursor cursor() {
        IntChar2ShortTableCursor cursor = delegate.cursor();
        return new IntChar2ShortTableCursor() {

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
            public int row() {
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
