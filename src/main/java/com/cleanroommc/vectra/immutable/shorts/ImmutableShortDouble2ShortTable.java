/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleShortConsumer;
import com.cleanroommc.vectra.api.function.ShortDoubleToShortFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2ShortTable;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortDouble2ShortHashTable;

public final class ImmutableShortDouble2ShortTable implements ShortDouble2ShortTable, Immutable {

    private static final ShortDouble2ShortTable EMPTY = new ImmutableShortDouble2ShortTable(new ShortDouble2ShortHashTable());

    private final ShortDouble2ShortTable delegate;

    private ImmutableShortDouble2ShortTable(ShortDouble2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ShortDouble2ShortTable of() {
        return EMPTY;
    }

    public static ShortDouble2ShortTable copyOf(ShortDouble2ShortTable source) {
        if (source instanceof ImmutableShortDouble2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortDouble2ShortHashTable copy = new ShortDouble2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortDouble2ShortTable(copy);
    }

    public static ShortDouble2ShortTable wrap(ShortDouble2ShortTable target) {
        if (target instanceof ImmutableShortDouble2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortDouble2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(short row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(short row, double column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(short row, double column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short row, double column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short row, double column, ShortDoubleToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortDouble2ShortTableCursor cursor() {
        ShortDouble2ShortTableCursor cursor = delegate.cursor();
        return new ShortDouble2ShortTableCursor() {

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
