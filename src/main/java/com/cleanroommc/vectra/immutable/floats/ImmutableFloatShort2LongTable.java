/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortLongConsumer;
import com.cleanroommc.vectra.api.function.FloatShortToLongFunction;
import com.cleanroommc.vectra.api.table.floats.FloatShort2LongTable;
import com.cleanroommc.vectra.api.table.floats.FloatShort2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatShort2LongHashTable;

public final class ImmutableFloatShort2LongTable implements FloatShort2LongTable, Immutable {

    private static final FloatShort2LongTable EMPTY = new ImmutableFloatShort2LongTable(new FloatShort2LongHashTable());

    private final FloatShort2LongTable delegate;

    private ImmutableFloatShort2LongTable(FloatShort2LongTable delegate) {
        this.delegate = delegate;
    }

    public static FloatShort2LongTable of() {
        return EMPTY;
    }

    public static FloatShort2LongTable copyOf(FloatShort2LongTable source) {
        if (source instanceof ImmutableFloatShort2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatShort2LongHashTable copy = new FloatShort2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatShort2LongTable(copy);
    }

    public static FloatShort2LongTable wrap(FloatShort2LongTable target) {
        if (target instanceof ImmutableFloatShort2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatShort2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(float row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(float row, short column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(float row, short column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(float row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(float row, short column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(float row, short column, FloatShortToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatShort2LongTableCursor cursor() {
        FloatShort2LongTableCursor cursor = delegate.cursor();
        return new FloatShort2LongTableCursor() {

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
