/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatCharIntConsumer;
import com.cleanroommc.vectra.api.function.FloatCharToIntFunction;
import com.cleanroommc.vectra.api.table.floats.FloatChar2IntTable;
import com.cleanroommc.vectra.api.table.floats.FloatChar2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatChar2IntHashTable;

public final class ImmutableFloatChar2IntTable implements FloatChar2IntTable, Immutable {

    private static final FloatChar2IntTable EMPTY = new ImmutableFloatChar2IntTable(new FloatChar2IntHashTable());

    private final FloatChar2IntTable delegate;

    private ImmutableFloatChar2IntTable(FloatChar2IntTable delegate) {
        this.delegate = delegate;
    }

    public static FloatChar2IntTable of() {
        return EMPTY;
    }

    public static FloatChar2IntTable copyOf(FloatChar2IntTable source) {
        if (source instanceof ImmutableFloatChar2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatChar2IntHashTable copy = new FloatChar2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatChar2IntTable(copy);
    }

    public static FloatChar2IntTable wrap(FloatChar2IntTable target) {
        if (target instanceof ImmutableFloatChar2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatChar2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(float row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(float row, char column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(float row, char column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(float row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(float row, char column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(float row, char column, FloatCharToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatChar2IntTableCursor cursor() {
        FloatChar2IntTableCursor cursor = delegate.cursor();
        return new FloatChar2IntTableCursor() {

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
