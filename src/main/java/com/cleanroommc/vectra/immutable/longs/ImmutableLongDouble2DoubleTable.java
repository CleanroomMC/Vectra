/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongDoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.LongDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.table.longs.LongDouble2DoubleTable;
import com.cleanroommc.vectra.api.table.longs.LongDouble2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongDouble2DoubleHashTable;

public final class ImmutableLongDouble2DoubleTable implements LongDouble2DoubleTable, Immutable {

    private static final LongDouble2DoubleTable EMPTY = new ImmutableLongDouble2DoubleTable(new LongDouble2DoubleHashTable());

    private final LongDouble2DoubleTable delegate;

    private ImmutableLongDouble2DoubleTable(LongDouble2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static LongDouble2DoubleTable of() {
        return EMPTY;
    }

    public static LongDouble2DoubleTable copyOf(LongDouble2DoubleTable source) {
        if (source instanceof ImmutableLongDouble2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongDouble2DoubleHashTable copy = new LongDouble2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongDouble2DoubleTable(copy);
    }

    public static LongDouble2DoubleTable wrap(LongDouble2DoubleTable target) {
        if (target instanceof ImmutableLongDouble2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongDouble2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(long row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(long row, double column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(long row, double column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(long row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(long row, double column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(long row, double column, LongDoubleToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongDouble2DoubleTableCursor cursor() {
        LongDouble2DoubleTableCursor cursor = delegate.cursor();
        return new LongDouble2DoubleTableCursor() {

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
