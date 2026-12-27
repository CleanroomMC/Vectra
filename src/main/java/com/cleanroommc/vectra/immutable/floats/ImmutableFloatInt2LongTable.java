/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntLongConsumer;
import com.cleanroommc.vectra.api.function.FloatIntToLongFunction;
import com.cleanroommc.vectra.api.table.floats.FloatInt2LongTable;
import com.cleanroommc.vectra.api.table.floats.FloatInt2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatInt2LongHashTable;

public final class ImmutableFloatInt2LongTable implements FloatInt2LongTable, Immutable {

    private static final FloatInt2LongTable EMPTY = new ImmutableFloatInt2LongTable(new FloatInt2LongHashTable());

    private final FloatInt2LongTable delegate;

    private ImmutableFloatInt2LongTable(FloatInt2LongTable delegate) {
        this.delegate = delegate;
    }

    public static FloatInt2LongTable of() {
        return EMPTY;
    }

    public static FloatInt2LongTable copyOf(FloatInt2LongTable source) {
        if (source instanceof ImmutableFloatInt2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatInt2LongHashTable copy = new FloatInt2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatInt2LongTable(copy);
    }

    public static FloatInt2LongTable wrap(FloatInt2LongTable target) {
        if (target instanceof ImmutableFloatInt2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatInt2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(float row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(float row, int column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(float row, int column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(float row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(float row, int column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(float row, int column, FloatIntToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatInt2LongTableCursor cursor() {
        FloatInt2LongTableCursor cursor = delegate.cursor();
        return new FloatInt2LongTableCursor() {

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
