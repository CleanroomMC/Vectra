/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntFloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntFloatToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntFloat2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntFloat2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntFloat2DoubleHashTable;

public final class ImmutableIntFloat2DoubleTable implements IntFloat2DoubleTable, Immutable {

    private static final IntFloat2DoubleTable EMPTY = new ImmutableIntFloat2DoubleTable(new IntFloat2DoubleHashTable());

    private final IntFloat2DoubleTable delegate;

    private ImmutableIntFloat2DoubleTable(IntFloat2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static IntFloat2DoubleTable of() {
        return EMPTY;
    }

    public static IntFloat2DoubleTable copyOf(IntFloat2DoubleTable source) {
        if (source instanceof ImmutableIntFloat2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntFloat2DoubleHashTable copy = new IntFloat2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntFloat2DoubleTable(copy);
    }

    public static IntFloat2DoubleTable wrap(IntFloat2DoubleTable target) {
        if (target instanceof ImmutableIntFloat2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntFloat2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(int row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(int row, float column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(int row, float column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(int row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(int row, float column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(int row, float column, IntFloatToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntFloat2DoubleTableCursor cursor() {
        IntFloat2DoubleTableCursor cursor = delegate.cursor();
        return new IntFloat2DoubleTableCursor() {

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
            public float column() {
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
