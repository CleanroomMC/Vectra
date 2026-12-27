/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntCharDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntCharToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntChar2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntChar2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntChar2DoubleHashTable;

public final class ImmutableIntChar2DoubleTable implements IntChar2DoubleTable, Immutable {

    private static final IntChar2DoubleTable EMPTY = new ImmutableIntChar2DoubleTable(new IntChar2DoubleHashTable());

    private final IntChar2DoubleTable delegate;

    private ImmutableIntChar2DoubleTable(IntChar2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static IntChar2DoubleTable of() {
        return EMPTY;
    }

    public static IntChar2DoubleTable copyOf(IntChar2DoubleTable source) {
        if (source instanceof ImmutableIntChar2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntChar2DoubleHashTable copy = new IntChar2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntChar2DoubleTable(copy);
    }

    public static IntChar2DoubleTable wrap(IntChar2DoubleTable target) {
        if (target instanceof ImmutableIntChar2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntChar2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(int row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(int row, char column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(int row, char column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(int row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(int row, char column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(int row, char column, IntCharToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntChar2DoubleTableCursor cursor() {
        IntChar2DoubleTableCursor cursor = delegate.cursor();
        return new IntChar2DoubleTableCursor() {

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
            public char column() {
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
