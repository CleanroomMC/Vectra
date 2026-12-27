/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatLongLongConsumer;
import com.cleanroommc.vectra.api.function.FloatLongToLongFunction;
import com.cleanroommc.vectra.api.table.floats.FloatLong2LongTable;
import com.cleanroommc.vectra.api.table.floats.FloatLong2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatLong2LongHashTable;

public final class ImmutableFloatLong2LongTable implements FloatLong2LongTable, Immutable {

    private static final FloatLong2LongTable EMPTY = new ImmutableFloatLong2LongTable(new FloatLong2LongHashTable());

    private final FloatLong2LongTable delegate;

    private ImmutableFloatLong2LongTable(FloatLong2LongTable delegate) {
        this.delegate = delegate;
    }

    public static FloatLong2LongTable of() {
        return EMPTY;
    }

    public static FloatLong2LongTable copyOf(FloatLong2LongTable source) {
        if (source instanceof ImmutableFloatLong2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatLong2LongHashTable copy = new FloatLong2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatLong2LongTable(copy);
    }

    public static FloatLong2LongTable wrap(FloatLong2LongTable target) {
        if (target instanceof ImmutableFloatLong2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatLong2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(float row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(float row, long column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(float row, long column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(float row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(float row, long column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(float row, long column, FloatLongToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatLong2LongTableCursor cursor() {
        FloatLong2LongTableCursor cursor = delegate.cursor();
        return new FloatLong2LongTableCursor() {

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
