/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleIntConsumer;
import com.cleanroommc.vectra.api.function.FloatDoubleToIntFunction;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2IntTable;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatDouble2IntHashTable;

public final class ImmutableFloatDouble2IntTable implements FloatDouble2IntTable, Immutable {

    private static final FloatDouble2IntTable EMPTY = new ImmutableFloatDouble2IntTable(new FloatDouble2IntHashTable());

    private final FloatDouble2IntTable delegate;

    private ImmutableFloatDouble2IntTable(FloatDouble2IntTable delegate) {
        this.delegate = delegate;
    }

    public static FloatDouble2IntTable of() {
        return EMPTY;
    }

    public static FloatDouble2IntTable copyOf(FloatDouble2IntTable source) {
        if (source instanceof ImmutableFloatDouble2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatDouble2IntHashTable copy = new FloatDouble2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatDouble2IntTable(copy);
    }

    public static FloatDouble2IntTable wrap(FloatDouble2IntTable target) {
        if (target instanceof ImmutableFloatDouble2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatDouble2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(float row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(float row, double column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(float row, double column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(float row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(float row, double column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(float row, double column, FloatDoubleToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatDouble2IntTableCursor cursor() {
        FloatDouble2IntTableCursor cursor = delegate.cursor();
        return new FloatDouble2IntTableCursor() {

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
            public double column() {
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
