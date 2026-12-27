/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortShortConsumer;
import com.cleanroommc.vectra.api.function.FloatShortToShortFunction;
import com.cleanroommc.vectra.api.table.floats.FloatShort2ShortTable;
import com.cleanroommc.vectra.api.table.floats.FloatShort2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatShort2ShortHashTable;

public final class ImmutableFloatShort2ShortTable implements FloatShort2ShortTable, Immutable {

    private static final FloatShort2ShortTable EMPTY = new ImmutableFloatShort2ShortTable(new FloatShort2ShortHashTable());

    private final FloatShort2ShortTable delegate;

    private ImmutableFloatShort2ShortTable(FloatShort2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static FloatShort2ShortTable of() {
        return EMPTY;
    }

    public static FloatShort2ShortTable copyOf(FloatShort2ShortTable source) {
        if (source instanceof ImmutableFloatShort2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatShort2ShortHashTable copy = new FloatShort2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatShort2ShortTable(copy);
    }

    public static FloatShort2ShortTable wrap(FloatShort2ShortTable target) {
        if (target instanceof ImmutableFloatShort2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatShort2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(float row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(float row, short column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(float row, short column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(float row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(float row, short column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(float row, short column, FloatShortToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatShort2ShortTableCursor cursor() {
        FloatShort2ShortTableCursor cursor = delegate.cursor();
        return new FloatShort2ShortTableCursor() {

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
            public short column() {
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
