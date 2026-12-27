/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatBinaryOperator;
import com.cleanroommc.vectra.api.function.FloatFloatFloatConsumer;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2FloatTable;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatFloat2FloatHashTable;

public final class ImmutableFloatFloat2FloatTable implements FloatFloat2FloatTable, Immutable {

    private static final FloatFloat2FloatTable EMPTY = new ImmutableFloatFloat2FloatTable(new FloatFloat2FloatHashTable());

    private final FloatFloat2FloatTable delegate;

    private ImmutableFloatFloat2FloatTable(FloatFloat2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static FloatFloat2FloatTable of() {
        return EMPTY;
    }

    public static FloatFloat2FloatTable copyOf(FloatFloat2FloatTable source) {
        if (source instanceof ImmutableFloatFloat2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatFloat2FloatHashTable copy = new FloatFloat2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatFloat2FloatTable(copy);
    }

    public static FloatFloat2FloatTable wrap(FloatFloat2FloatTable target) {
        if (target instanceof ImmutableFloatFloat2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatFloat2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(float row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(float row, float column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(float row, float column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float row, float column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float row, float column, FloatBinaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatFloat2FloatTableCursor cursor() {
        FloatFloat2FloatTableCursor cursor = delegate.cursor();
        return new FloatFloat2FloatTableCursor() {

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
