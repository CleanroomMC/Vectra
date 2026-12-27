/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntShortFloatConsumer;
import com.cleanroommc.vectra.api.function.IntShortToFloatFunction;
import com.cleanroommc.vectra.api.table.ints.IntShort2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntShort2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntShort2FloatHashTable;

public final class ImmutableIntShort2FloatTable implements IntShort2FloatTable, Immutable {

    private static final IntShort2FloatTable EMPTY = new ImmutableIntShort2FloatTable(new IntShort2FloatHashTable());

    private final IntShort2FloatTable delegate;

    private ImmutableIntShort2FloatTable(IntShort2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static IntShort2FloatTable of() {
        return EMPTY;
    }

    public static IntShort2FloatTable copyOf(IntShort2FloatTable source) {
        if (source instanceof ImmutableIntShort2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntShort2FloatHashTable copy = new IntShort2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntShort2FloatTable(copy);
    }

    public static IntShort2FloatTable wrap(IntShort2FloatTable target) {
        if (target instanceof ImmutableIntShort2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntShort2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(int row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(int row, short column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(int row, short column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(int row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(int row, short column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(int row, short column, IntShortToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntShort2FloatTableCursor cursor() {
        IntShort2FloatTableCursor cursor = delegate.cursor();
        return new IntShort2FloatTableCursor() {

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
            public short column() {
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
