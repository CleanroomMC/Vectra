/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongDoubleShortConsumer;
import com.cleanroommc.vectra.api.function.LongDoubleToShortFunction;
import com.cleanroommc.vectra.api.table.longs.LongDouble2ShortTable;
import com.cleanroommc.vectra.api.table.longs.LongDouble2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongDouble2ShortHashTable;

public final class ImmutableLongDouble2ShortTable implements LongDouble2ShortTable, Immutable {

    private static final LongDouble2ShortTable EMPTY = new ImmutableLongDouble2ShortTable(new LongDouble2ShortHashTable());

    private final LongDouble2ShortTable delegate;

    private ImmutableLongDouble2ShortTable(LongDouble2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static LongDouble2ShortTable of() {
        return EMPTY;
    }

    public static LongDouble2ShortTable copyOf(LongDouble2ShortTable source) {
        if (source instanceof ImmutableLongDouble2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongDouble2ShortHashTable copy = new LongDouble2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongDouble2ShortTable(copy);
    }

    public static LongDouble2ShortTable wrap(LongDouble2ShortTable target) {
        if (target instanceof ImmutableLongDouble2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongDouble2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(long row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(long row, double column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(long row, double column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(long row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(long row, double column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(long row, double column, LongDoubleToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongDouble2ShortTableCursor cursor() {
        LongDouble2ShortTableCursor cursor = delegate.cursor();
        return new LongDouble2ShortTableCursor() {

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
