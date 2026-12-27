/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongShortShortConsumer;
import com.cleanroommc.vectra.api.function.LongShortToShortFunction;
import com.cleanroommc.vectra.api.table.longs.LongShort2ShortTable;
import com.cleanroommc.vectra.api.table.longs.LongShort2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongShort2ShortHashTable;

public final class ImmutableLongShort2ShortTable implements LongShort2ShortTable, Immutable {

    private static final LongShort2ShortTable EMPTY = new ImmutableLongShort2ShortTable(new LongShort2ShortHashTable());

    private final LongShort2ShortTable delegate;

    private ImmutableLongShort2ShortTable(LongShort2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static LongShort2ShortTable of() {
        return EMPTY;
    }

    public static LongShort2ShortTable copyOf(LongShort2ShortTable source) {
        if (source instanceof ImmutableLongShort2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongShort2ShortHashTable copy = new LongShort2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongShort2ShortTable(copy);
    }

    public static LongShort2ShortTable wrap(LongShort2ShortTable target) {
        if (target instanceof ImmutableLongShort2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongShort2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(long row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(long row, short column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(long row, short column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(long row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(long row, short column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(long row, short column, LongShortToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongShort2ShortTableCursor cursor() {
        LongShort2ShortTableCursor cursor = delegate.cursor();
        return new LongShort2ShortTableCursor() {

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
