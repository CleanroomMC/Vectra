/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortIntFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortIntToFloatFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2FloatTable;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortInt2FloatHashTable;

public final class ImmutableShortInt2FloatTable implements ShortInt2FloatTable, Immutable {

    private static final ShortInt2FloatTable EMPTY = new ImmutableShortInt2FloatTable(new ShortInt2FloatHashTable());

    private final ShortInt2FloatTable delegate;

    private ImmutableShortInt2FloatTable(ShortInt2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static ShortInt2FloatTable of() {
        return EMPTY;
    }

    public static ShortInt2FloatTable copyOf(ShortInt2FloatTable source) {
        if (source instanceof ImmutableShortInt2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortInt2FloatHashTable copy = new ShortInt2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortInt2FloatTable(copy);
    }

    public static ShortInt2FloatTable wrap(ShortInt2FloatTable target) {
        if (target instanceof ImmutableShortInt2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortInt2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(short row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(short row, int column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(short row, int column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short row, int column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short row, int column, ShortIntToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortInt2FloatTableCursor cursor() {
        ShortInt2FloatTableCursor cursor = delegate.cursor();
        return new ShortInt2FloatTableCursor() {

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
