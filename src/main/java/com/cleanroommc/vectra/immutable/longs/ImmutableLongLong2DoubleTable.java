/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongLongDoubleConsumer;
import com.cleanroommc.vectra.api.function.LongLongToDoubleFunction;
import com.cleanroommc.vectra.api.table.longs.LongLong2DoubleTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongLong2DoubleHashTable;

public final class ImmutableLongLong2DoubleTable implements LongLong2DoubleTable, Immutable {

    private static final LongLong2DoubleTable EMPTY = new ImmutableLongLong2DoubleTable(new LongLong2DoubleHashTable());

    private final LongLong2DoubleTable delegate;

    private ImmutableLongLong2DoubleTable(LongLong2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static LongLong2DoubleTable of() {
        return EMPTY;
    }

    public static LongLong2DoubleTable copyOf(LongLong2DoubleTable source) {
        if (source instanceof ImmutableLongLong2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongLong2DoubleHashTable copy = new LongLong2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongLong2DoubleTable(copy);
    }

    public static LongLong2DoubleTable wrap(LongLong2DoubleTable target) {
        if (target instanceof ImmutableLongLong2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongLong2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(long row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(long row, long column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(long row, long column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(long row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(long row, long column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(long row, long column, LongLongToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongLong2DoubleTableCursor cursor() {
        LongLong2DoubleTableCursor cursor = delegate.cursor();
        return new LongLong2DoubleTableCursor() {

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
