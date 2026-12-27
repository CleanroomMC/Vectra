/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntLongToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntLong2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntLong2DoubleHashTable;

public final class ImmutableIntLong2DoubleTable implements IntLong2DoubleTable, Immutable {

    private static final IntLong2DoubleTable EMPTY = new ImmutableIntLong2DoubleTable(new IntLong2DoubleHashTable());

    private final IntLong2DoubleTable delegate;

    private ImmutableIntLong2DoubleTable(IntLong2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static IntLong2DoubleTable of() {
        return EMPTY;
    }

    public static IntLong2DoubleTable copyOf(IntLong2DoubleTable source) {
        if (source instanceof ImmutableIntLong2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntLong2DoubleHashTable copy = new IntLong2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntLong2DoubleTable(copy);
    }

    public static IntLong2DoubleTable wrap(IntLong2DoubleTable target) {
        if (target instanceof ImmutableIntLong2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntLong2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(int row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(int row, long column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(int row, long column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(int row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(int row, long column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(int row, long column, IntLongToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntLong2DoubleTableCursor cursor() {
        IntLong2DoubleTableCursor cursor = delegate.cursor();
        return new IntLong2DoubleTableCursor() {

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
