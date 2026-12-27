/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongFloatConsumer;
import com.cleanroommc.vectra.api.function.IntLongToFloatFunction;
import com.cleanroommc.vectra.api.table.ints.IntLong2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntLong2FloatHashTable;

public final class ImmutableIntLong2FloatTable implements IntLong2FloatTable, Immutable {

    private static final IntLong2FloatTable EMPTY = new ImmutableIntLong2FloatTable(new IntLong2FloatHashTable());

    private final IntLong2FloatTable delegate;

    private ImmutableIntLong2FloatTable(IntLong2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static IntLong2FloatTable of() {
        return EMPTY;
    }

    public static IntLong2FloatTable copyOf(IntLong2FloatTable source) {
        if (source instanceof ImmutableIntLong2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntLong2FloatHashTable copy = new IntLong2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntLong2FloatTable(copy);
    }

    public static IntLong2FloatTable wrap(IntLong2FloatTable target) {
        if (target instanceof ImmutableIntLong2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntLong2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(int row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(int row, long column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(int row, long column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(int row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(int row, long column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(int row, long column, IntLongToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntLong2FloatTableCursor cursor() {
        IntLong2FloatTableCursor cursor = delegate.cursor();
        return new IntLong2FloatTableCursor() {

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
