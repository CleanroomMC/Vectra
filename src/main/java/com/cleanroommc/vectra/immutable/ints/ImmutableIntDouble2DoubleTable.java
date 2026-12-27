/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntDouble2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntDouble2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntDouble2DoubleHashTable;

public final class ImmutableIntDouble2DoubleTable implements IntDouble2DoubleTable, Immutable {

    private static final IntDouble2DoubleTable EMPTY = new ImmutableIntDouble2DoubleTable(new IntDouble2DoubleHashTable());

    private final IntDouble2DoubleTable delegate;

    private ImmutableIntDouble2DoubleTable(IntDouble2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static IntDouble2DoubleTable of() {
        return EMPTY;
    }

    public static IntDouble2DoubleTable copyOf(IntDouble2DoubleTable source) {
        if (source instanceof ImmutableIntDouble2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntDouble2DoubleHashTable copy = new IntDouble2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntDouble2DoubleTable(copy);
    }

    public static IntDouble2DoubleTable wrap(IntDouble2DoubleTable target) {
        if (target instanceof ImmutableIntDouble2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntDouble2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(int row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(int row, double column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(int row, double column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(int row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(int row, double column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(int row, double column, IntDoubleToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntDouble2DoubleTableCursor cursor() {
        IntDouble2DoubleTableCursor cursor = delegate.cursor();
        return new IntDouble2DoubleTableCursor() {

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
            public int row() {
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
