/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleLongConsumer;
import com.cleanroommc.vectra.api.function.IntDoubleToLongFunction;
import com.cleanroommc.vectra.api.table.ints.IntDouble2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntDouble2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntDouble2LongHashTable;

public final class ImmutableIntDouble2LongTable implements IntDouble2LongTable, Immutable {

    private static final IntDouble2LongTable EMPTY = new ImmutableIntDouble2LongTable(new IntDouble2LongHashTable());

    private final IntDouble2LongTable delegate;

    private ImmutableIntDouble2LongTable(IntDouble2LongTable delegate) {
        this.delegate = delegate;
    }

    public static IntDouble2LongTable of() {
        return EMPTY;
    }

    public static IntDouble2LongTable copyOf(IntDouble2LongTable source) {
        if (source instanceof ImmutableIntDouble2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntDouble2LongHashTable copy = new IntDouble2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntDouble2LongTable(copy);
    }

    public static IntDouble2LongTable wrap(IntDouble2LongTable target) {
        if (target instanceof ImmutableIntDouble2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntDouble2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(int row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(int row, double column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(int row, double column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int row, double column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int row, double column, IntDoubleToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntDouble2LongTableCursor cursor() {
        IntDouble2LongTableCursor cursor = delegate.cursor();
        return new IntDouble2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
