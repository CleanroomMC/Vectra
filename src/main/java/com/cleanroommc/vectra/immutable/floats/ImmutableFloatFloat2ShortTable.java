/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatFloatShortConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatToShortFunction;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2ShortTable;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatFloat2ShortHashTable;

public final class ImmutableFloatFloat2ShortTable implements FloatFloat2ShortTable, Immutable {

    private static final FloatFloat2ShortTable EMPTY = new ImmutableFloatFloat2ShortTable(new FloatFloat2ShortHashTable());

    private final FloatFloat2ShortTable delegate;

    private ImmutableFloatFloat2ShortTable(FloatFloat2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static FloatFloat2ShortTable of() {
        return EMPTY;
    }

    public static FloatFloat2ShortTable copyOf(FloatFloat2ShortTable source) {
        if (source instanceof ImmutableFloatFloat2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatFloat2ShortHashTable copy = new FloatFloat2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatFloat2ShortTable(copy);
    }

    public static FloatFloat2ShortTable wrap(FloatFloat2ShortTable target) {
        if (target instanceof ImmutableFloatFloat2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatFloat2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(float row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(float row, float column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(float row, float column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(float row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(float row, float column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(float row, float column, FloatFloatToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatFloat2ShortTableCursor cursor() {
        FloatFloat2ShortTableCursor cursor = delegate.cursor();
        return new FloatFloat2ShortTableCursor() {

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
            public float column() {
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
