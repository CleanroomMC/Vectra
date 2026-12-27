/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntFloatFloatConsumer;
import com.cleanroommc.vectra.api.function.IntFloatToFloatFunction;
import com.cleanroommc.vectra.api.table.ints.IntFloat2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntFloat2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntFloat2FloatHashTable;

public final class ImmutableIntFloat2FloatTable implements IntFloat2FloatTable, Immutable {

    private static final IntFloat2FloatTable EMPTY = new ImmutableIntFloat2FloatTable(new IntFloat2FloatHashTable());

    private final IntFloat2FloatTable delegate;

    private ImmutableIntFloat2FloatTable(IntFloat2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static IntFloat2FloatTable of() {
        return EMPTY;
    }

    public static IntFloat2FloatTable copyOf(IntFloat2FloatTable source) {
        if (source instanceof ImmutableIntFloat2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntFloat2FloatHashTable copy = new IntFloat2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntFloat2FloatTable(copy);
    }

    public static IntFloat2FloatTable wrap(IntFloat2FloatTable target) {
        if (target instanceof ImmutableIntFloat2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntFloat2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(int row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(int row, float column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(int row, float column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(int row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(int row, float column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(int row, float column, IntFloatToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntFloat2FloatTableCursor cursor() {
        IntFloat2FloatTableCursor cursor = delegate.cursor();
        return new IntFloat2FloatTableCursor() {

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
            public float column() {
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
