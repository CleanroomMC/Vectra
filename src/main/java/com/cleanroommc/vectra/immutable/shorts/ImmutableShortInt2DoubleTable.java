/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2DoubleTable;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortInt2DoubleHashTable;

public final class ImmutableShortInt2DoubleTable implements ShortInt2DoubleTable, Immutable {

    private static final ShortInt2DoubleTable EMPTY = new ImmutableShortInt2DoubleTable(new ShortInt2DoubleHashTable());

    private final ShortInt2DoubleTable delegate;

    private ImmutableShortInt2DoubleTable(ShortInt2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ShortInt2DoubleTable of() {
        return EMPTY;
    }

    public static ShortInt2DoubleTable copyOf(ShortInt2DoubleTable source) {
        if (source instanceof ImmutableShortInt2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortInt2DoubleHashTable copy = new ShortInt2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortInt2DoubleTable(copy);
    }

    public static ShortInt2DoubleTable wrap(ShortInt2DoubleTable target) {
        if (target instanceof ImmutableShortInt2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortInt2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(short row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(short row, int column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(short row, int column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(short row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(short row, int column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(short row, int column, ShortIntToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortInt2DoubleTableCursor cursor() {
        ShortInt2DoubleTableCursor cursor = delegate.cursor();
        return new ShortInt2DoubleTableCursor() {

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
