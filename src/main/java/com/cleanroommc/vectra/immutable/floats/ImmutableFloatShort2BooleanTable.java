/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatShortToBooleanFunction;
import com.cleanroommc.vectra.api.table.floats.FloatShort2BooleanTable;
import com.cleanroommc.vectra.api.table.floats.FloatShort2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatShort2BooleanHashTable;

public final class ImmutableFloatShort2BooleanTable implements FloatShort2BooleanTable, Immutable {

    private static final FloatShort2BooleanTable EMPTY = new ImmutableFloatShort2BooleanTable(new FloatShort2BooleanHashTable());

    private final FloatShort2BooleanTable delegate;

    private ImmutableFloatShort2BooleanTable(FloatShort2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static FloatShort2BooleanTable of() {
        return EMPTY;
    }

    public static FloatShort2BooleanTable copyOf(FloatShort2BooleanTable source) {
        if (source instanceof ImmutableFloatShort2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatShort2BooleanHashTable copy = new FloatShort2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatShort2BooleanTable(copy);
    }

    public static FloatShort2BooleanTable wrap(FloatShort2BooleanTable target) {
        if (target instanceof ImmutableFloatShort2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatShort2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(float row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(float row, short column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(float row, short column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float row, short column, FloatShortToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatShort2BooleanTableCursor cursor() {
        FloatShort2BooleanTableCursor cursor = delegate.cursor();
        return new FloatShort2BooleanTableCursor() {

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
