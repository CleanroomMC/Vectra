/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongFloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongFloatToBooleanFunction;
import com.cleanroommc.vectra.api.table.longs.LongFloat2BooleanTable;
import com.cleanroommc.vectra.api.table.longs.LongFloat2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongFloat2BooleanHashTable;

public final class ImmutableLongFloat2BooleanTable implements LongFloat2BooleanTable, Immutable {

    private static final LongFloat2BooleanTable EMPTY = new ImmutableLongFloat2BooleanTable(new LongFloat2BooleanHashTable());

    private final LongFloat2BooleanTable delegate;

    private ImmutableLongFloat2BooleanTable(LongFloat2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static LongFloat2BooleanTable of() {
        return EMPTY;
    }

    public static LongFloat2BooleanTable copyOf(LongFloat2BooleanTable source) {
        if (source instanceof ImmutableLongFloat2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongFloat2BooleanHashTable copy = new LongFloat2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongFloat2BooleanTable(copy);
    }

    public static LongFloat2BooleanTable wrap(LongFloat2BooleanTable target) {
        if (target instanceof ImmutableLongFloat2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongFloat2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(long row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(long row, float column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(long row, float column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(long row, float column, LongFloatToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongFloat2BooleanTableCursor cursor() {
        LongFloat2BooleanTableCursor cursor = delegate.cursor();
        return new LongFloat2BooleanTableCursor() {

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
