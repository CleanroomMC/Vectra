/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongCharBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongCharToBooleanFunction;
import com.cleanroommc.vectra.api.table.longs.LongChar2BooleanTable;
import com.cleanroommc.vectra.api.table.longs.LongChar2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongChar2BooleanHashTable;

public final class ImmutableLongChar2BooleanTable implements LongChar2BooleanTable, Immutable {

    private static final LongChar2BooleanTable EMPTY = new ImmutableLongChar2BooleanTable(new LongChar2BooleanHashTable());

    private final LongChar2BooleanTable delegate;

    private ImmutableLongChar2BooleanTable(LongChar2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static LongChar2BooleanTable of() {
        return EMPTY;
    }

    public static LongChar2BooleanTable copyOf(LongChar2BooleanTable source) {
        if (source instanceof ImmutableLongChar2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongChar2BooleanHashTable copy = new LongChar2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongChar2BooleanTable(copy);
    }

    public static LongChar2BooleanTable wrap(LongChar2BooleanTable target) {
        if (target instanceof ImmutableLongChar2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongChar2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(long row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(long row, char column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(long row, char column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(long row, char column, LongCharToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongChar2BooleanTableCursor cursor() {
        LongChar2BooleanTableCursor cursor = delegate.cursor();
        return new LongChar2BooleanTableCursor() {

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
            public char column() {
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
