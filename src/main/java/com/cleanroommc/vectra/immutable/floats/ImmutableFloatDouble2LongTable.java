/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleLongConsumer;
import com.cleanroommc.vectra.api.function.FloatDoubleToLongFunction;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2LongTable;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatDouble2LongHashTable;

public final class ImmutableFloatDouble2LongTable implements FloatDouble2LongTable, Immutable {

    private static final FloatDouble2LongTable EMPTY = new ImmutableFloatDouble2LongTable(new FloatDouble2LongHashTable());

    private final FloatDouble2LongTable delegate;

    private ImmutableFloatDouble2LongTable(FloatDouble2LongTable delegate) {
        this.delegate = delegate;
    }

    public static FloatDouble2LongTable of() {
        return EMPTY;
    }

    public static FloatDouble2LongTable copyOf(FloatDouble2LongTable source) {
        if (source instanceof ImmutableFloatDouble2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatDouble2LongHashTable copy = new FloatDouble2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatDouble2LongTable(copy);
    }

    public static FloatDouble2LongTable wrap(FloatDouble2LongTable target) {
        if (target instanceof ImmutableFloatDouble2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatDouble2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(float row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(float row, double column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(float row, double column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(float row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(float row, double column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(float row, double column, FloatDoubleToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatDouble2LongTableCursor cursor() {
        FloatDouble2LongTableCursor cursor = delegate.cursor();
        return new FloatDouble2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
