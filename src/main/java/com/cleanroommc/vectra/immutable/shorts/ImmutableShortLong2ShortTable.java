/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongShortConsumer;
import com.cleanroommc.vectra.api.function.ShortLongToShortFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2ShortTable;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortLong2ShortHashTable;

public final class ImmutableShortLong2ShortTable implements ShortLong2ShortTable, Immutable {

    private static final ShortLong2ShortTable EMPTY = new ImmutableShortLong2ShortTable(new ShortLong2ShortHashTable());

    private final ShortLong2ShortTable delegate;

    private ImmutableShortLong2ShortTable(ShortLong2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ShortLong2ShortTable of() {
        return EMPTY;
    }

    public static ShortLong2ShortTable copyOf(ShortLong2ShortTable source) {
        if (source instanceof ImmutableShortLong2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortLong2ShortHashTable copy = new ShortLong2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortLong2ShortTable(copy);
    }

    public static ShortLong2ShortTable wrap(ShortLong2ShortTable target) {
        if (target instanceof ImmutableShortLong2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortLong2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(short row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(short row, long column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(short row, long column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short row, long column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short row, long column, ShortLongToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortLong2ShortTableCursor cursor() {
        ShortLong2ShortTableCursor cursor = delegate.cursor();
        return new ShortLong2ShortTableCursor() {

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
            public short row() {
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
