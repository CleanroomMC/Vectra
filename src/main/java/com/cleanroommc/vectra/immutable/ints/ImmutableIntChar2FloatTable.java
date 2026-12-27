/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntCharFloatConsumer;
import com.cleanroommc.vectra.api.function.IntCharToFloatFunction;
import com.cleanroommc.vectra.api.table.ints.IntChar2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntChar2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntChar2FloatHashTable;

public final class ImmutableIntChar2FloatTable implements IntChar2FloatTable, Immutable {

    private static final IntChar2FloatTable EMPTY = new ImmutableIntChar2FloatTable(new IntChar2FloatHashTable());

    private final IntChar2FloatTable delegate;

    private ImmutableIntChar2FloatTable(IntChar2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static IntChar2FloatTable of() {
        return EMPTY;
    }

    public static IntChar2FloatTable copyOf(IntChar2FloatTable source) {
        if (source instanceof ImmutableIntChar2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntChar2FloatHashTable copy = new IntChar2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntChar2FloatTable(copy);
    }

    public static IntChar2FloatTable wrap(IntChar2FloatTable target) {
        if (target instanceof ImmutableIntChar2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntChar2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(int row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(int row, char column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(int row, char column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(int row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(int row, char column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(int row, char column, IntCharToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntChar2FloatTableCursor cursor() {
        IntChar2FloatTableCursor cursor = delegate.cursor();
        return new IntChar2FloatTableCursor() {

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
            public char column() {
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
