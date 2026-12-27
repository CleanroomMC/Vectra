/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongLongBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongLongToBooleanFunction;
import com.cleanroommc.vectra.api.table.longs.LongLong2BooleanTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongLong2BooleanHashTable;

public final class ImmutableLongLong2BooleanTable implements LongLong2BooleanTable, Immutable {

    private static final LongLong2BooleanTable EMPTY = new ImmutableLongLong2BooleanTable(new LongLong2BooleanHashTable());

    private final LongLong2BooleanTable delegate;

    private ImmutableLongLong2BooleanTable(LongLong2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static LongLong2BooleanTable of() {
        return EMPTY;
    }

    public static LongLong2BooleanTable copyOf(LongLong2BooleanTable source) {
        if (source instanceof ImmutableLongLong2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongLong2BooleanHashTable copy = new LongLong2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongLong2BooleanTable(copy);
    }

    public static LongLong2BooleanTable wrap(LongLong2BooleanTable target) {
        if (target instanceof ImmutableLongLong2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongLong2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(long row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(long row, long column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(long row, long column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(long row, long column, LongLongToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongLong2BooleanTableCursor cursor() {
        LongLong2BooleanTableCursor cursor = delegate.cursor();
        return new LongLong2BooleanTableCursor() {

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
