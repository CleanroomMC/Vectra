/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2DoubleTable;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortDouble2DoubleHashTable;

public final class ImmutableShortDouble2DoubleTable implements ShortDouble2DoubleTable, Immutable {

    private static final ShortDouble2DoubleTable EMPTY = new ImmutableShortDouble2DoubleTable(new ShortDouble2DoubleHashTable());

    private final ShortDouble2DoubleTable delegate;

    private ImmutableShortDouble2DoubleTable(ShortDouble2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ShortDouble2DoubleTable of() {
        return EMPTY;
    }

    public static ShortDouble2DoubleTable copyOf(ShortDouble2DoubleTable source) {
        if (source instanceof ImmutableShortDouble2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortDouble2DoubleHashTable copy = new ShortDouble2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortDouble2DoubleTable(copy);
    }

    public static ShortDouble2DoubleTable wrap(ShortDouble2DoubleTable target) {
        if (target instanceof ImmutableShortDouble2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortDouble2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(short row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(short row, double column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(short row, double column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(short row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(short row, double column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(short row, double column, ShortDoubleToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortDouble2DoubleTableCursor cursor() {
        ShortDouble2DoubleTableCursor cursor = delegate.cursor();
        return new ShortDouble2DoubleTableCursor() {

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
