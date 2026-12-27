/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleCharConsumer;
import com.cleanroommc.vectra.api.function.FloatDoubleToCharFunction;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2CharTable;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatDouble2CharHashTable;

public final class ImmutableFloatDouble2CharTable implements FloatDouble2CharTable, Immutable {

    private static final FloatDouble2CharTable EMPTY = new ImmutableFloatDouble2CharTable(new FloatDouble2CharHashTable());

    private final FloatDouble2CharTable delegate;

    private ImmutableFloatDouble2CharTable(FloatDouble2CharTable delegate) {
        this.delegate = delegate;
    }

    public static FloatDouble2CharTable of() {
        return EMPTY;
    }

    public static FloatDouble2CharTable copyOf(FloatDouble2CharTable source) {
        if (source instanceof ImmutableFloatDouble2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatDouble2CharHashTable copy = new FloatDouble2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatDouble2CharTable(copy);
    }

    public static FloatDouble2CharTable wrap(FloatDouble2CharTable target) {
        if (target instanceof ImmutableFloatDouble2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatDouble2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(float row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(float row, double column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(float row, double column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float row, double column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float row, double column, FloatDoubleToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatDouble2CharTableCursor cursor() {
        FloatDouble2CharTableCursor cursor = delegate.cursor();
        return new FloatDouble2CharTableCursor() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
