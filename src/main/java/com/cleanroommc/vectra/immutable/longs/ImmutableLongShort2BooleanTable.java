/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongShortToBooleanFunction;
import com.cleanroommc.vectra.api.table.longs.LongShort2BooleanTable;
import com.cleanroommc.vectra.api.table.longs.LongShort2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongShort2BooleanHashTable;

public final class ImmutableLongShort2BooleanTable implements LongShort2BooleanTable, Immutable {

    private static final LongShort2BooleanTable EMPTY = new ImmutableLongShort2BooleanTable(new LongShort2BooleanHashTable());

    private final LongShort2BooleanTable delegate;

    private ImmutableLongShort2BooleanTable(LongShort2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static LongShort2BooleanTable of() {
        return EMPTY;
    }

    public static LongShort2BooleanTable copyOf(LongShort2BooleanTable source) {
        if (source instanceof ImmutableLongShort2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongShort2BooleanHashTable copy = new LongShort2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongShort2BooleanTable(copy);
    }

    public static LongShort2BooleanTable wrap(LongShort2BooleanTable target) {
        if (target instanceof ImmutableLongShort2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongShort2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(long row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(long row, short column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(long row, short column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(long row, short column, LongShortToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongShort2BooleanTableCursor cursor() {
        LongShort2BooleanTableCursor cursor = delegate.cursor();
        return new LongShort2BooleanTableCursor() {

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
