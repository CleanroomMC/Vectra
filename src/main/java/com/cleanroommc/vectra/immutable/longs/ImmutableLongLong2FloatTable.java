/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongLongFloatConsumer;
import com.cleanroommc.vectra.api.function.LongLongToFloatFunction;
import com.cleanroommc.vectra.api.table.longs.LongLong2FloatTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongLong2FloatHashTable;

public final class ImmutableLongLong2FloatTable implements LongLong2FloatTable, Immutable {

    private static final LongLong2FloatTable EMPTY = new ImmutableLongLong2FloatTable(new LongLong2FloatHashTable());

    private final LongLong2FloatTable delegate;

    private ImmutableLongLong2FloatTable(LongLong2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static LongLong2FloatTable of() {
        return EMPTY;
    }

    public static LongLong2FloatTable copyOf(LongLong2FloatTable source) {
        if (source instanceof ImmutableLongLong2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongLong2FloatHashTable copy = new LongLong2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongLong2FloatTable(copy);
    }

    public static LongLong2FloatTable wrap(LongLong2FloatTable target) {
        if (target instanceof ImmutableLongLong2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongLong2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(long row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(long row, long column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(long row, long column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(long row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(long row, long column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(long row, long column, LongLongToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongLong2FloatTableCursor cursor() {
        LongLong2FloatTableCursor cursor = delegate.cursor();
        return new LongLong2FloatTableCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
