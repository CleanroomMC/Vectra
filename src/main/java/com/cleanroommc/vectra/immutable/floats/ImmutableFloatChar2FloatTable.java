/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatCharFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatCharToFloatFunction;
import com.cleanroommc.vectra.api.table.floats.FloatChar2FloatTable;
import com.cleanroommc.vectra.api.table.floats.FloatChar2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatChar2FloatHashTable;

public final class ImmutableFloatChar2FloatTable implements FloatChar2FloatTable, Immutable {

    private static final FloatChar2FloatTable EMPTY = new ImmutableFloatChar2FloatTable(new FloatChar2FloatHashTable());

    private final FloatChar2FloatTable delegate;

    private ImmutableFloatChar2FloatTable(FloatChar2FloatTable delegate) {
        this.delegate = delegate;
    }

    public static FloatChar2FloatTable of() {
        return EMPTY;
    }

    public static FloatChar2FloatTable copyOf(FloatChar2FloatTable source) {
        if (source instanceof ImmutableFloatChar2FloatTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatChar2FloatHashTable copy = new FloatChar2FloatHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatChar2FloatTable(copy);
    }

    public static FloatChar2FloatTable wrap(FloatChar2FloatTable target) {
        if (target instanceof ImmutableFloatChar2FloatTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatChar2FloatTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(float row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(float row, char column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(float row, char column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float row, char column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float row, char column, FloatCharToFloatFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharFloatConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatChar2FloatTableCursor cursor() {
        FloatChar2FloatTableCursor cursor = delegate.cursor();
        return new FloatChar2FloatTableCursor() {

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
