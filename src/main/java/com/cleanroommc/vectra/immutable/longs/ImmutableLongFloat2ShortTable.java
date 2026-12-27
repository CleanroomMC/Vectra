/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongFloatShortConsumer;
import com.cleanroommc.vectra.api.function.LongFloatToShortFunction;
import com.cleanroommc.vectra.api.table.longs.LongFloat2ShortTable;
import com.cleanroommc.vectra.api.table.longs.LongFloat2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongFloat2ShortHashTable;

public final class ImmutableLongFloat2ShortTable implements LongFloat2ShortTable, Immutable {

    private static final LongFloat2ShortTable EMPTY = new ImmutableLongFloat2ShortTable(new LongFloat2ShortHashTable());

    private final LongFloat2ShortTable delegate;

    private ImmutableLongFloat2ShortTable(LongFloat2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static LongFloat2ShortTable of() {
        return EMPTY;
    }

    public static LongFloat2ShortTable copyOf(LongFloat2ShortTable source) {
        if (source instanceof ImmutableLongFloat2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongFloat2ShortHashTable copy = new LongFloat2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongFloat2ShortTable(copy);
    }

    public static LongFloat2ShortTable wrap(LongFloat2ShortTable target) {
        if (target instanceof ImmutableLongFloat2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongFloat2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(long row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(long row, float column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(long row, float column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(long row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(long row, float column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(long row, float column, LongFloatToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongFloat2ShortTableCursor cursor() {
        LongFloat2ShortTableCursor cursor = delegate.cursor();
        return new LongFloat2ShortTableCursor() {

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
