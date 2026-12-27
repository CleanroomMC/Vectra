/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongCharShortConsumer;
import com.cleanroommc.vectra.api.function.LongCharToShortFunction;
import com.cleanroommc.vectra.api.table.longs.LongChar2ShortTable;
import com.cleanroommc.vectra.api.table.longs.LongChar2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongChar2ShortHashTable;

public final class ImmutableLongChar2ShortTable implements LongChar2ShortTable, Immutable {

    private static final LongChar2ShortTable EMPTY = new ImmutableLongChar2ShortTable(new LongChar2ShortHashTable());

    private final LongChar2ShortTable delegate;

    private ImmutableLongChar2ShortTable(LongChar2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static LongChar2ShortTable of() {
        return EMPTY;
    }

    public static LongChar2ShortTable copyOf(LongChar2ShortTable source) {
        if (source instanceof ImmutableLongChar2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongChar2ShortHashTable copy = new LongChar2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongChar2ShortTable(copy);
    }

    public static LongChar2ShortTable wrap(LongChar2ShortTable target) {
        if (target instanceof ImmutableLongChar2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongChar2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(long row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(long row, char column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(long row, char column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(long row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(long row, char column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(long row, char column, LongCharToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongChar2ShortTableCursor cursor() {
        LongChar2ShortTableCursor cursor = delegate.cursor();
        return new LongChar2ShortTableCursor() {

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
            public long row() {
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
