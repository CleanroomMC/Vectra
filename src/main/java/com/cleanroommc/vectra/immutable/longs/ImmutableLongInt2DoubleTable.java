/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.LongIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.longs.LongInt2DoubleTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongInt2DoubleHashTable;

public final class ImmutableLongInt2DoubleTable implements LongInt2DoubleTable, Immutable {

    private static final LongInt2DoubleTable EMPTY = new ImmutableLongInt2DoubleTable(new LongInt2DoubleHashTable());

    private final LongInt2DoubleTable delegate;

    private ImmutableLongInt2DoubleTable(LongInt2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static LongInt2DoubleTable of() {
        return EMPTY;
    }

    public static LongInt2DoubleTable copyOf(LongInt2DoubleTable source) {
        if (source instanceof ImmutableLongInt2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongInt2DoubleHashTable copy = new LongInt2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongInt2DoubleTable(copy);
    }

    public static LongInt2DoubleTable wrap(LongInt2DoubleTable target) {
        if (target instanceof ImmutableLongInt2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongInt2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(long row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(long row, int column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(long row, int column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(long row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(long row, int column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(long row, int column, LongIntToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongInt2DoubleTableCursor cursor() {
        LongInt2DoubleTableCursor cursor = delegate.cursor();
        return new LongInt2DoubleTableCursor() {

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
            public long row() {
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
