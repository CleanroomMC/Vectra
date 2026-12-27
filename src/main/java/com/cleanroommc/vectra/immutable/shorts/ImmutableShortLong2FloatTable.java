/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortLongToFloatFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2FloatTable;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortLong2FloatHashTable;

public final class ImmutableShortLong2FloatTable implements ShortLong2FloatTable, Immutable {

    private static final ShortLong2FloatTable EMPTY = new ImmutableShortLong2FloatTable(new ShortLong2FloatHashTable());

    private final ShortLong2FloatTable delegate;

    private ImmutableShortLong2FloatTable(ShortLong2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ShortLong2FloatTable of() {
        return EMPTY;
    }

    public static ShortLong2FloatTable copyOf(ShortLong2FloatTable source) {
        if (source instanceof ImmutableShortLong2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortLong2FloatHashTable copy = new ShortLong2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortLong2FloatTable(copy);
    }

    public static ShortLong2FloatTable wrap(ShortLong2FloatTable target) {
        if (target instanceof ImmutableShortLong2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortLong2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(short row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(short row, long column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(short row, long column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short row, long column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short row, long column, ShortLongToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortLong2FloatTableCursor cursor() {
        ShortLong2FloatTableCursor cursor = delegate.cursor();
        return new ShortLong2FloatTableCursor() {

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
            public short row() {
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
