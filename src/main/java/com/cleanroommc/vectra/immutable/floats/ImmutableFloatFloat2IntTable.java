/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatFloatIntConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatToIntFunction;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2IntTable;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatFloat2IntHashTable;

public final class ImmutableFloatFloat2IntTable implements FloatFloat2IntTable, Immutable {

    private static final FloatFloat2IntTable EMPTY = new ImmutableFloatFloat2IntTable(new FloatFloat2IntHashTable());

    private final FloatFloat2IntTable delegate;

    private ImmutableFloatFloat2IntTable(FloatFloat2IntTable delegate) {
        this.delegate = delegate;
    }

    public static FloatFloat2IntTable of() {
        return EMPTY;
    }

    public static FloatFloat2IntTable copyOf(FloatFloat2IntTable source) {
        if (source instanceof ImmutableFloatFloat2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatFloat2IntHashTable copy = new FloatFloat2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatFloat2IntTable(copy);
    }

    public static FloatFloat2IntTable wrap(FloatFloat2IntTable target) {
        if (target instanceof ImmutableFloatFloat2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatFloat2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(float row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(float row, float column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(float row, float column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(float row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(float row, float column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(float row, float column, FloatFloatToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatFloat2IntTableCursor cursor() {
        FloatFloat2IntTableCursor cursor = delegate.cursor();
        return new FloatFloat2IntTableCursor() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
