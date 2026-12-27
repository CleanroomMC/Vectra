/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatLongShortConsumer;
import com.cleanroommc.vectra.api.function.FloatLongToShortFunction;
import com.cleanroommc.vectra.api.table.floats.FloatLong2ShortTable;
import com.cleanroommc.vectra.api.table.floats.FloatLong2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatLong2ShortHashTable;

public final class ImmutableFloatLong2ShortTable implements FloatLong2ShortTable, Immutable {

    private static final FloatLong2ShortTable EMPTY = new ImmutableFloatLong2ShortTable(new FloatLong2ShortHashTable());

    private final FloatLong2ShortTable delegate;

    private ImmutableFloatLong2ShortTable(FloatLong2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static FloatLong2ShortTable of() {
        return EMPTY;
    }

    public static FloatLong2ShortTable copyOf(FloatLong2ShortTable source) {
        if (source instanceof ImmutableFloatLong2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatLong2ShortHashTable copy = new FloatLong2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatLong2ShortTable(copy);
    }

    public static FloatLong2ShortTable wrap(FloatLong2ShortTable target) {
        if (target instanceof ImmutableFloatLong2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatLong2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(float row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(float row, long column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(float row, long column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(float row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(float row, long column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(float row, long column, FloatLongToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatLong2ShortTableCursor cursor() {
        FloatLong2ShortTableCursor cursor = delegate.cursor();
        return new FloatLong2ShortTableCursor() {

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
            public long column() {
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
