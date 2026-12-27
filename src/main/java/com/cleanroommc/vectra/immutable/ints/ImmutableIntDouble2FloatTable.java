/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.IntDoubleToFloatFunction;
import com.cleanroommc.vectra.api.table.ints.IntDouble2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntDouble2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntDouble2FloatHashTable;

public final class ImmutableIntDouble2FloatTable implements IntDouble2FloatTable, Immutable {

    private static final IntDouble2FloatTable EMPTY = new ImmutableIntDouble2FloatTable(new IntDouble2FloatHashTable());

    private final IntDouble2FloatTable delegate;

    private ImmutableIntDouble2FloatTable(IntDouble2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static IntDouble2FloatTable of() {
        return EMPTY;
    }

    public static IntDouble2FloatTable copyOf(IntDouble2FloatTable source) {
        if (source instanceof ImmutableIntDouble2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntDouble2FloatHashTable copy = new IntDouble2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntDouble2FloatTable(copy);
    }

    public static IntDouble2FloatTable wrap(IntDouble2FloatTable target) {
        if (target instanceof ImmutableIntDouble2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntDouble2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(int row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(int row, double column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(int row, double column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(int row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(int row, double column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(int row, double column, IntDoubleToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntDouble2FloatTableCursor cursor() {
        IntDouble2FloatTableCursor cursor = delegate.cursor();
        return new IntDouble2FloatTableCursor() {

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
