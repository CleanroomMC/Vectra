/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntShortConsumer;
import com.cleanroommc.vectra.api.function.FloatIntToShortFunction;
import com.cleanroommc.vectra.api.table.floats.FloatInt2ShortTable;
import com.cleanroommc.vectra.api.table.floats.FloatInt2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatInt2ShortHashTable;

public final class ImmutableFloatInt2ShortTable implements FloatInt2ShortTable, Immutable {

    private static final FloatInt2ShortTable EMPTY = new ImmutableFloatInt2ShortTable(new FloatInt2ShortHashTable());

    private final FloatInt2ShortTable delegate;

    private ImmutableFloatInt2ShortTable(FloatInt2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static FloatInt2ShortTable of() {
        return EMPTY;
    }

    public static FloatInt2ShortTable copyOf(FloatInt2ShortTable source) {
        if (source instanceof ImmutableFloatInt2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatInt2ShortHashTable copy = new FloatInt2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatInt2ShortTable(copy);
    }

    public static FloatInt2ShortTable wrap(FloatInt2ShortTable target) {
        if (target instanceof ImmutableFloatInt2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatInt2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(float row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(float row, int column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(float row, int column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(float row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(float row, int column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(float row, int column, FloatIntToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatInt2ShortTableCursor cursor() {
        FloatInt2ShortTableCursor cursor = delegate.cursor();
        return new FloatInt2ShortTableCursor() {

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
            public float row() {
                return cursor.row();
            }

            @Override
            public int column() {
                return cursor.column();
            }

            @Override
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
