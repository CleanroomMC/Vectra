/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatFloatLongConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatToLongFunction;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2LongTable;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatFloat2LongHashTable;

public final class ImmutableFloatFloat2LongTable implements FloatFloat2LongTable, Immutable {

    private static final FloatFloat2LongTable EMPTY = new ImmutableFloatFloat2LongTable(new FloatFloat2LongHashTable());

    private final FloatFloat2LongTable delegate;

    private ImmutableFloatFloat2LongTable(FloatFloat2LongTable delegate) {
        this.delegate = delegate;
    }

    public static FloatFloat2LongTable of() {
        return EMPTY;
    }

    public static FloatFloat2LongTable copyOf(FloatFloat2LongTable source) {
        if (source instanceof ImmutableFloatFloat2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatFloat2LongHashTable copy = new FloatFloat2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatFloat2LongTable(copy);
    }

    public static FloatFloat2LongTable wrap(FloatFloat2LongTable target) {
        if (target instanceof ImmutableFloatFloat2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatFloat2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(float row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(float row, float column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(float row, float column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(float row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(float row, float column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(float row, float column, FloatFloatToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatFloat2LongTableCursor cursor() {
        FloatFloat2LongTableCursor cursor = delegate.cursor();
        return new FloatFloat2LongTableCursor() {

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
