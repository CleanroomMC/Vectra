/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleShortConsumer;
import com.cleanroommc.vectra.api.function.FloatDoubleToShortFunction;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2ShortTable;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatDouble2ShortHashTable;

public final class ImmutableFloatDouble2ShortTable implements FloatDouble2ShortTable, Immutable {

    private static final FloatDouble2ShortTable EMPTY = new ImmutableFloatDouble2ShortTable(new FloatDouble2ShortHashTable());

    private final FloatDouble2ShortTable delegate;

    private ImmutableFloatDouble2ShortTable(FloatDouble2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static FloatDouble2ShortTable of() {
        return EMPTY;
    }

    public static FloatDouble2ShortTable copyOf(FloatDouble2ShortTable source) {
        if (source instanceof ImmutableFloatDouble2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatDouble2ShortHashTable copy = new FloatDouble2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatDouble2ShortTable(copy);
    }

    public static FloatDouble2ShortTable wrap(FloatDouble2ShortTable target) {
        if (target instanceof ImmutableFloatDouble2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatDouble2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(float row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(float row, double column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(float row, double column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(float row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(float row, double column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(float row, double column, FloatDoubleToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatDouble2ShortTableCursor cursor() {
        FloatDouble2ShortTableCursor cursor = delegate.cursor();
        return new FloatDouble2ShortTableCursor() {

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
            public double column() {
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
