/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntShortToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntShort2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntShort2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntShort2DoubleHashTable;

public final class ImmutableIntShort2DoubleTable implements IntShort2DoubleTable, Immutable {

    private static final IntShort2DoubleTable EMPTY = new ImmutableIntShort2DoubleTable(new IntShort2DoubleHashTable());

    private final IntShort2DoubleTable delegate;

    private ImmutableIntShort2DoubleTable(IntShort2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static IntShort2DoubleTable of() {
        return EMPTY;
    }

    public static IntShort2DoubleTable copyOf(IntShort2DoubleTable source) {
        if (source instanceof ImmutableIntShort2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntShort2DoubleHashTable copy = new IntShort2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntShort2DoubleTable(copy);
    }

    public static IntShort2DoubleTable wrap(IntShort2DoubleTable target) {
        if (target instanceof ImmutableIntShort2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntShort2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(int row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(int row, short column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(int row, short column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(int row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(int row, short column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(int row, short column, IntShortToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntShort2DoubleTableCursor cursor() {
        IntShort2DoubleTableCursor cursor = delegate.cursor();
        return new IntShort2DoubleTableCursor() {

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
