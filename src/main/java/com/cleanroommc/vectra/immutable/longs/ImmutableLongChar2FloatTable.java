/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongCharFloatConsumer;
import com.cleanroommc.vectra.api.function.LongCharToFloatFunction;
import com.cleanroommc.vectra.api.table.longs.LongChar2FloatTable;
import com.cleanroommc.vectra.api.table.longs.LongChar2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongChar2FloatHashTable;

public final class ImmutableLongChar2FloatTable implements LongChar2FloatTable, Immutable {

    private static final LongChar2FloatTable EMPTY = new ImmutableLongChar2FloatTable(new LongChar2FloatHashTable());

    private final LongChar2FloatTable delegate;

    private ImmutableLongChar2FloatTable(LongChar2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static LongChar2FloatTable of() {
        return EMPTY;
    }

    public static LongChar2FloatTable copyOf(LongChar2FloatTable source) {
        if (source instanceof ImmutableLongChar2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongChar2FloatHashTable copy = new LongChar2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongChar2FloatTable(copy);
    }

    public static LongChar2FloatTable wrap(LongChar2FloatTable target) {
        if (target instanceof ImmutableLongChar2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongChar2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(long row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(long row, char column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(long row, char column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(long row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(long row, char column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(long row, char column, LongCharToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongChar2FloatTableCursor cursor() {
        LongChar2FloatTableCursor cursor = delegate.cursor();
        return new LongChar2FloatTableCursor() {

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
