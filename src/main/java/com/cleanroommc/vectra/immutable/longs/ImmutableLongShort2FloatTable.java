/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongShortFloatConsumer;
import com.cleanroommc.vectra.api.function.LongShortToFloatFunction;
import com.cleanroommc.vectra.api.table.longs.LongShort2FloatTable;
import com.cleanroommc.vectra.api.table.longs.LongShort2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongShort2FloatHashTable;

public final class ImmutableLongShort2FloatTable implements LongShort2FloatTable, Immutable {

    private static final LongShort2FloatTable EMPTY = new ImmutableLongShort2FloatTable(new LongShort2FloatHashTable());

    private final LongShort2FloatTable delegate;

    private ImmutableLongShort2FloatTable(LongShort2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static LongShort2FloatTable of() {
        return EMPTY;
    }

    public static LongShort2FloatTable copyOf(LongShort2FloatTable source) {
        if (source instanceof ImmutableLongShort2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongShort2FloatHashTable copy = new LongShort2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongShort2FloatTable(copy);
    }

    public static LongShort2FloatTable wrap(LongShort2FloatTable target) {
        if (target instanceof ImmutableLongShort2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongShort2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(long row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(long row, short column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(long row, short column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(long row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(long row, short column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(long row, short column, LongShortToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongShort2FloatTableCursor cursor() {
        LongShort2FloatTableCursor cursor = delegate.cursor();
        return new LongShort2FloatTableCursor() {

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
