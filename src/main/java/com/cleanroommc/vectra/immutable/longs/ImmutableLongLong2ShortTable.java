/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongLongShortConsumer;
import com.cleanroommc.vectra.api.function.LongLongToShortFunction;
import com.cleanroommc.vectra.api.table.longs.LongLong2ShortTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongLong2ShortHashTable;

public final class ImmutableLongLong2ShortTable implements LongLong2ShortTable, Immutable {

    private static final LongLong2ShortTable EMPTY = new ImmutableLongLong2ShortTable(new LongLong2ShortHashTable());

    private final LongLong2ShortTable delegate;

    private ImmutableLongLong2ShortTable(LongLong2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static LongLong2ShortTable of() {
        return EMPTY;
    }

    public static LongLong2ShortTable copyOf(LongLong2ShortTable source) {
        if (source instanceof ImmutableLongLong2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongLong2ShortHashTable copy = new LongLong2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongLong2ShortTable(copy);
    }

    public static LongLong2ShortTable wrap(LongLong2ShortTable target) {
        if (target instanceof ImmutableLongLong2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongLong2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(long row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(long row, long column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(long row, long column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(long row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(long row, long column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(long row, long column, LongLongToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongLong2ShortTableCursor cursor() {
        LongLong2ShortTableCursor cursor = delegate.cursor();
        return new LongLong2ShortTableCursor() {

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
