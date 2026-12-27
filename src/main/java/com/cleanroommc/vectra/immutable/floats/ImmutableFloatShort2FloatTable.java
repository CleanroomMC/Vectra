/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatShortToFloatFunction;
import com.cleanroommc.vectra.api.table.floats.FloatShort2FloatTable;
import com.cleanroommc.vectra.api.table.floats.FloatShort2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatShort2FloatHashTable;

public final class ImmutableFloatShort2FloatTable implements FloatShort2FloatTable, Immutable {

    private static final FloatShort2FloatTable EMPTY = new ImmutableFloatShort2FloatTable(new FloatShort2FloatHashTable());

    private final FloatShort2FloatTable delegate;

    private ImmutableFloatShort2FloatTable(FloatShort2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static FloatShort2FloatTable of() {
        return EMPTY;
    }

    public static FloatShort2FloatTable copyOf(FloatShort2FloatTable source) {
        if (source instanceof ImmutableFloatShort2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatShort2FloatHashTable copy = new FloatShort2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatShort2FloatTable(copy);
    }

    public static FloatShort2FloatTable wrap(FloatShort2FloatTable target) {
        if (target instanceof ImmutableFloatShort2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatShort2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(float row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(float row, short column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(float row, short column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float row, short column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float row, short column, FloatShortToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatShort2FloatTableCursor cursor() {
        FloatShort2FloatTableCursor cursor = delegate.cursor();
        return new FloatShort2FloatTableCursor() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
