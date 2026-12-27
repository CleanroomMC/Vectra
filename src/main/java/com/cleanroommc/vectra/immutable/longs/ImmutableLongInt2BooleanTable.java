/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongIntToBooleanFunction;
import com.cleanroommc.vectra.api.table.longs.LongInt2BooleanTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongInt2BooleanHashTable;

public final class ImmutableLongInt2BooleanTable implements LongInt2BooleanTable, Immutable {

    private static final LongInt2BooleanTable EMPTY = new ImmutableLongInt2BooleanTable(new LongInt2BooleanHashTable());

    private final LongInt2BooleanTable delegate;

    private ImmutableLongInt2BooleanTable(LongInt2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static LongInt2BooleanTable of() {
        return EMPTY;
    }

    public static LongInt2BooleanTable copyOf(LongInt2BooleanTable source) {
        if (source instanceof ImmutableLongInt2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongInt2BooleanHashTable copy = new LongInt2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongInt2BooleanTable(copy);
    }

    public static LongInt2BooleanTable wrap(LongInt2BooleanTable target) {
        if (target instanceof ImmutableLongInt2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongInt2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(long row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(long row, int column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(long row, int column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(long row, int column, LongIntToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongInt2BooleanTableCursor cursor() {
        LongInt2BooleanTableCursor cursor = delegate.cursor();
        return new LongInt2BooleanTableCursor() {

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
