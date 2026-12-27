/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.LongShortToDoubleFunction;
import com.cleanroommc.vectra.api.table.longs.LongShort2DoubleTable;
import com.cleanroommc.vectra.api.table.longs.LongShort2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongShort2DoubleHashTable;

public final class ImmutableLongShort2DoubleTable implements LongShort2DoubleTable, Immutable {

    private static final LongShort2DoubleTable EMPTY = new ImmutableLongShort2DoubleTable(new LongShort2DoubleHashTable());

    private final LongShort2DoubleTable delegate;

    private ImmutableLongShort2DoubleTable(LongShort2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static LongShort2DoubleTable of() {
        return EMPTY;
    }

    public static LongShort2DoubleTable copyOf(LongShort2DoubleTable source) {
        if (source instanceof ImmutableLongShort2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongShort2DoubleHashTable copy = new LongShort2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongShort2DoubleTable(copy);
    }

    public static LongShort2DoubleTable wrap(LongShort2DoubleTable target) {
        if (target instanceof ImmutableLongShort2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongShort2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(long row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(long row, short column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(long row, short column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(long row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(long row, short column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(long row, short column, LongShortToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongShort2DoubleTableCursor cursor() {
        LongShort2DoubleTableCursor cursor = delegate.cursor();
        return new LongShort2DoubleTableCursor() {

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
