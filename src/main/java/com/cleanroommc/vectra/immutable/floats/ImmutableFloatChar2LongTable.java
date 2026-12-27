/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatCharLongConsumer;
import com.cleanroommc.vectra.api.function.FloatCharToLongFunction;
import com.cleanroommc.vectra.api.table.floats.FloatChar2LongTable;
import com.cleanroommc.vectra.api.table.floats.FloatChar2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatChar2LongHashTable;

public final class ImmutableFloatChar2LongTable implements FloatChar2LongTable, Immutable {

    private static final FloatChar2LongTable EMPTY = new ImmutableFloatChar2LongTable(new FloatChar2LongHashTable());

    private final FloatChar2LongTable delegate;

    private ImmutableFloatChar2LongTable(FloatChar2LongTable delegate) {
        this.delegate = delegate;
    }

    public static FloatChar2LongTable of() {
        return EMPTY;
    }

    public static FloatChar2LongTable copyOf(FloatChar2LongTable source) {
        if (source instanceof ImmutableFloatChar2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatChar2LongHashTable copy = new FloatChar2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatChar2LongTable(copy);
    }

    public static FloatChar2LongTable wrap(FloatChar2LongTable target) {
        if (target instanceof ImmutableFloatChar2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatChar2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(float row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(float row, char column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(float row, char column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(float row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(float row, char column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(float row, char column, FloatCharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatChar2LongTableCursor cursor() {
        FloatChar2LongTableCursor cursor = delegate.cursor();
        return new FloatChar2LongTableCursor() {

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
            public char column() {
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
