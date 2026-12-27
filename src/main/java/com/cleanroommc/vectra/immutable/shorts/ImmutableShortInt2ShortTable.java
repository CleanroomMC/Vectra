/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortIntShortConsumer;
import com.cleanroommc.vectra.api.function.ShortIntToShortFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2ShortTable;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortInt2ShortHashTable;

public final class ImmutableShortInt2ShortTable implements ShortInt2ShortTable, Immutable {

    private static final ShortInt2ShortTable EMPTY = new ImmutableShortInt2ShortTable(new ShortInt2ShortHashTable());

    private final ShortInt2ShortTable delegate;

    private ImmutableShortInt2ShortTable(ShortInt2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ShortInt2ShortTable of() {
        return EMPTY;
    }

    public static ShortInt2ShortTable copyOf(ShortInt2ShortTable source) {
        if (source instanceof ImmutableShortInt2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortInt2ShortHashTable copy = new ShortInt2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortInt2ShortTable(copy);
    }

    public static ShortInt2ShortTable wrap(ShortInt2ShortTable target) {
        if (target instanceof ImmutableShortInt2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortInt2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(short row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(short row, int column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(short row, int column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short row, int column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short row, int column, ShortIntToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortInt2ShortTableCursor cursor() {
        ShortInt2ShortTableCursor cursor = delegate.cursor();
        return new ShortInt2ShortTableCursor() {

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
