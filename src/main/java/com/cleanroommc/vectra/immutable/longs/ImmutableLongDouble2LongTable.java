/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongDoubleLongConsumer;
import com.cleanroommc.vectra.api.function.LongDoubleToLongFunction;
import com.cleanroommc.vectra.api.table.longs.LongDouble2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongDouble2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongDouble2LongHashTable;

public final class ImmutableLongDouble2LongTable implements LongDouble2LongTable, Immutable {

    private static final LongDouble2LongTable EMPTY = new ImmutableLongDouble2LongTable(new LongDouble2LongHashTable());

    private final LongDouble2LongTable delegate;

    private ImmutableLongDouble2LongTable(LongDouble2LongTable delegate) {
        this.delegate = delegate;
    }

    public static LongDouble2LongTable of() {
        return EMPTY;
    }

    public static LongDouble2LongTable copyOf(LongDouble2LongTable source) {
        if (source instanceof ImmutableLongDouble2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongDouble2LongHashTable copy = new LongDouble2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongDouble2LongTable(copy);
    }

    public static LongDouble2LongTable wrap(LongDouble2LongTable target) {
        if (target instanceof ImmutableLongDouble2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongDouble2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(long row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(long row, double column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(long row, double column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(long row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(long row, double column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(long row, double column, LongDoubleToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongDouble2LongTableCursor cursor() {
        LongDouble2LongTableCursor cursor = delegate.cursor();
        return new LongDouble2LongTableCursor() {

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
