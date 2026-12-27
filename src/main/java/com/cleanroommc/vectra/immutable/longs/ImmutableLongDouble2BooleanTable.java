/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongDoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongDoubleToBooleanFunction;
import com.cleanroommc.vectra.api.table.longs.LongDouble2BooleanTable;
import com.cleanroommc.vectra.api.table.longs.LongDouble2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongDouble2BooleanHashTable;

public final class ImmutableLongDouble2BooleanTable implements LongDouble2BooleanTable, Immutable {

    private static final LongDouble2BooleanTable EMPTY = new ImmutableLongDouble2BooleanTable(new LongDouble2BooleanHashTable());

    private final LongDouble2BooleanTable delegate;

    private ImmutableLongDouble2BooleanTable(LongDouble2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static LongDouble2BooleanTable of() {
        return EMPTY;
    }

    public static LongDouble2BooleanTable copyOf(LongDouble2BooleanTable source) {
        if (source instanceof ImmutableLongDouble2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongDouble2BooleanHashTable copy = new LongDouble2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongDouble2BooleanTable(copy);
    }

    public static LongDouble2BooleanTable wrap(LongDouble2BooleanTable target) {
        if (target instanceof ImmutableLongDouble2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongDouble2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(long row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(long row, double column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(long row, double column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(long row, double column, LongDoubleToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongDouble2BooleanTableCursor cursor() {
        LongDouble2BooleanTableCursor cursor = delegate.cursor();
        return new LongDouble2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
