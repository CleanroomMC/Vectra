/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongFloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.LongFloatToDoubleFunction;
import com.cleanroommc.vectra.api.table.longs.LongFloat2DoubleTable;
import com.cleanroommc.vectra.api.table.longs.LongFloat2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongFloat2DoubleHashTable;

public final class ImmutableLongFloat2DoubleTable implements LongFloat2DoubleTable, Immutable {

    private static final LongFloat2DoubleTable EMPTY = new ImmutableLongFloat2DoubleTable(new LongFloat2DoubleHashTable());

    private final LongFloat2DoubleTable delegate;

    private ImmutableLongFloat2DoubleTable(LongFloat2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static LongFloat2DoubleTable of() {
        return EMPTY;
    }

    public static LongFloat2DoubleTable copyOf(LongFloat2DoubleTable source) {
        if (source instanceof ImmutableLongFloat2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongFloat2DoubleHashTable copy = new LongFloat2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongFloat2DoubleTable(copy);
    }

    public static LongFloat2DoubleTable wrap(LongFloat2DoubleTable target) {
        if (target instanceof ImmutableLongFloat2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongFloat2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(long row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(long row, float column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(long row, float column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(long row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(long row, float column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(long row, float column, LongFloatToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongFloat2DoubleTableCursor cursor() {
        LongFloat2DoubleTableCursor cursor = delegate.cursor();
        return new LongFloat2DoubleTableCursor() {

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
