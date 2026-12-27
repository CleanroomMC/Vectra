/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortLongToDoubleFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2DoubleTable;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortLong2DoubleHashTable;

public final class ImmutableShortLong2DoubleTable implements ShortLong2DoubleTable, Immutable {

    private static final ShortLong2DoubleTable EMPTY = new ImmutableShortLong2DoubleTable(new ShortLong2DoubleHashTable());

    private final ShortLong2DoubleTable delegate;

    private ImmutableShortLong2DoubleTable(ShortLong2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ShortLong2DoubleTable of() {
        return EMPTY;
    }

    public static ShortLong2DoubleTable copyOf(ShortLong2DoubleTable source) {
        if (source instanceof ImmutableShortLong2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortLong2DoubleHashTable copy = new ShortLong2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortLong2DoubleTable(copy);
    }

    public static ShortLong2DoubleTable wrap(ShortLong2DoubleTable target) {
        if (target instanceof ImmutableShortLong2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortLong2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(short row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(short row, long column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(short row, long column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(short row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(short row, long column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(short row, long column, ShortLongToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortLong2DoubleTableCursor cursor() {
        ShortLong2DoubleTableCursor cursor = delegate.cursor();
        return new ShortLong2DoubleTableCursor() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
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
