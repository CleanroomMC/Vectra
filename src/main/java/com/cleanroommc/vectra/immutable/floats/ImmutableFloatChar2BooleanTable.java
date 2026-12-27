/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatCharBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatCharToBooleanFunction;
import com.cleanroommc.vectra.api.table.floats.FloatChar2BooleanTable;
import com.cleanroommc.vectra.api.table.floats.FloatChar2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatChar2BooleanHashTable;

public final class ImmutableFloatChar2BooleanTable implements FloatChar2BooleanTable, Immutable {

    private static final FloatChar2BooleanTable EMPTY = new ImmutableFloatChar2BooleanTable(new FloatChar2BooleanHashTable());

    private final FloatChar2BooleanTable delegate;

    private ImmutableFloatChar2BooleanTable(FloatChar2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static FloatChar2BooleanTable of() {
        return EMPTY;
    }

    public static FloatChar2BooleanTable copyOf(FloatChar2BooleanTable source) {
        if (source instanceof ImmutableFloatChar2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatChar2BooleanHashTable copy = new FloatChar2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatChar2BooleanTable(copy);
    }

    public static FloatChar2BooleanTable wrap(FloatChar2BooleanTable target) {
        if (target instanceof ImmutableFloatChar2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatChar2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(float row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(float row, char column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(float row, char column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float row, char column, FloatCharToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatChar2BooleanTableCursor cursor() {
        FloatChar2BooleanTableCursor cursor = delegate.cursor();
        return new FloatChar2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
