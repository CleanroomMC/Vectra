/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongIntShortConsumer;
import com.cleanroommc.vectra.api.function.LongIntToShortFunction;
import com.cleanroommc.vectra.api.table.longs.LongInt2ShortTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongInt2ShortHashTable;

public final class ImmutableLongInt2ShortTable implements LongInt2ShortTable, Immutable {

    private static final LongInt2ShortTable EMPTY = new ImmutableLongInt2ShortTable(new LongInt2ShortHashTable());

    private final LongInt2ShortTable delegate;

    private ImmutableLongInt2ShortTable(LongInt2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static LongInt2ShortTable of() {
        return EMPTY;
    }

    public static LongInt2ShortTable copyOf(LongInt2ShortTable source) {
        if (source instanceof ImmutableLongInt2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongInt2ShortHashTable copy = new LongInt2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongInt2ShortTable(copy);
    }

    public static LongInt2ShortTable wrap(LongInt2ShortTable target) {
        if (target instanceof ImmutableLongInt2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongInt2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(long row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(long row, int column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(long row, int column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(long row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(long row, int column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(long row, int column, LongIntToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongInt2ShortTableCursor cursor() {
        LongInt2ShortTableCursor cursor = delegate.cursor();
        return new LongInt2ShortTableCursor() {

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
