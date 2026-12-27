/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongDoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.LongDoubleToFloatFunction;
import com.cleanroommc.vectra.api.table.longs.LongDouble2FloatTable;
import com.cleanroommc.vectra.api.table.longs.LongDouble2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongDouble2FloatHashTable;

public final class ImmutableLongDouble2FloatTable implements LongDouble2FloatTable, Immutable {

    private static final LongDouble2FloatTable EMPTY = new ImmutableLongDouble2FloatTable(new LongDouble2FloatHashTable());

    private final LongDouble2FloatTable delegate;

    private ImmutableLongDouble2FloatTable(LongDouble2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static LongDouble2FloatTable of() {
        return EMPTY;
    }

    public static LongDouble2FloatTable copyOf(LongDouble2FloatTable source) {
        if (source instanceof ImmutableLongDouble2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongDouble2FloatHashTable copy = new LongDouble2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongDouble2FloatTable(copy);
    }

    public static LongDouble2FloatTable wrap(LongDouble2FloatTable target) {
        if (target instanceof ImmutableLongDouble2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongDouble2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(long row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(long row, double column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(long row, double column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(long row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(long row, double column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(long row, double column, LongDoubleToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongDouble2FloatTableCursor cursor() {
        LongDouble2FloatTableCursor cursor = delegate.cursor();
        return new LongDouble2FloatTableCursor() {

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
