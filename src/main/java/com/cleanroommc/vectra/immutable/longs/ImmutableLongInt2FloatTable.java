/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongIntFloatConsumer;
import com.cleanroommc.vectra.api.function.LongIntToFloatFunction;
import com.cleanroommc.vectra.api.table.longs.LongInt2FloatTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongInt2FloatHashTable;

public final class ImmutableLongInt2FloatTable implements LongInt2FloatTable, Immutable {

    private static final LongInt2FloatTable EMPTY = new ImmutableLongInt2FloatTable(new LongInt2FloatHashTable());

    private final LongInt2FloatTable delegate;

    private ImmutableLongInt2FloatTable(LongInt2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static LongInt2FloatTable of() {
        return EMPTY;
    }

    public static LongInt2FloatTable copyOf(LongInt2FloatTable source) {
        if (source instanceof ImmutableLongInt2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongInt2FloatHashTable copy = new LongInt2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongInt2FloatTable(copy);
    }

    public static LongInt2FloatTable wrap(LongInt2FloatTable target) {
        if (target instanceof ImmutableLongInt2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongInt2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(long row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(long row, int column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(long row, int column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(long row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(long row, int column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(long row, int column, LongIntToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongInt2FloatTableCursor cursor() {
        LongInt2FloatTableCursor cursor = delegate.cursor();
        return new LongInt2FloatTableCursor() {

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
