/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntIntConsumer;
import com.cleanroommc.vectra.api.function.FloatIntToIntFunction;
import com.cleanroommc.vectra.api.table.floats.FloatInt2IntTable;
import com.cleanroommc.vectra.api.table.floats.FloatInt2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatInt2IntHashTable;

public final class ImmutableFloatInt2IntTable implements FloatInt2IntTable, Immutable {

    private static final FloatInt2IntTable EMPTY = new ImmutableFloatInt2IntTable(new FloatInt2IntHashTable());

    private final FloatInt2IntTable delegate;

    private ImmutableFloatInt2IntTable(FloatInt2IntTable delegate) {
        this.delegate = delegate;
    }

    public static FloatInt2IntTable of() {
        return EMPTY;
    }

    public static FloatInt2IntTable copyOf(FloatInt2IntTable source) {
        if (source instanceof ImmutableFloatInt2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatInt2IntHashTable copy = new FloatInt2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatInt2IntTable(copy);
    }

    public static FloatInt2IntTable wrap(FloatInt2IntTable target) {
        if (target instanceof ImmutableFloatInt2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatInt2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(float row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(float row, int column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(float row, int column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(float row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(float row, int column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(float row, int column, FloatIntToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatInt2IntTableCursor cursor() {
        FloatInt2IntTableCursor cursor = delegate.cursor();
        return new FloatInt2IntTableCursor() {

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
            public int column() {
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
