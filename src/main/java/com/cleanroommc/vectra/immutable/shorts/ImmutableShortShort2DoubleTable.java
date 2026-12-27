/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortShortToDoubleFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2DoubleTable;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortShort2DoubleHashTable;

public final class ImmutableShortShort2DoubleTable implements ShortShort2DoubleTable, Immutable {

    private static final ShortShort2DoubleTable EMPTY = new ImmutableShortShort2DoubleTable(new ShortShort2DoubleHashTable());

    private final ShortShort2DoubleTable delegate;

    private ImmutableShortShort2DoubleTable(ShortShort2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ShortShort2DoubleTable of() {
        return EMPTY;
    }

    public static ShortShort2DoubleTable copyOf(ShortShort2DoubleTable source) {
        if (source instanceof ImmutableShortShort2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortShort2DoubleHashTable copy = new ShortShort2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortShort2DoubleTable(copy);
    }

    public static ShortShort2DoubleTable wrap(ShortShort2DoubleTable target) {
        if (target instanceof ImmutableShortShort2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortShort2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(short row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(short row, short column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(short row, short column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(short row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(short row, short column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(short row, short column, ShortShortToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortShort2DoubleTableCursor cursor() {
        ShortShort2DoubleTableCursor cursor = delegate.cursor();
        return new ShortShort2DoubleTableCursor() {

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
            public short column() {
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
