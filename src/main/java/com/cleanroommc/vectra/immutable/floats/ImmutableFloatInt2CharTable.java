/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntCharConsumer;
import com.cleanroommc.vectra.api.function.FloatIntToCharFunction;
import com.cleanroommc.vectra.api.table.floats.FloatInt2CharTable;
import com.cleanroommc.vectra.api.table.floats.FloatInt2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatInt2CharHashTable;

public final class ImmutableFloatInt2CharTable implements FloatInt2CharTable, Immutable {

    private static final FloatInt2CharTable EMPTY = new ImmutableFloatInt2CharTable(new FloatInt2CharHashTable());

    private final FloatInt2CharTable delegate;

    private ImmutableFloatInt2CharTable(FloatInt2CharTable delegate) {
        this.delegate = delegate;
    }

    public static FloatInt2CharTable of() {
        return EMPTY;
    }

    public static FloatInt2CharTable copyOf(FloatInt2CharTable source) {
        if (source instanceof ImmutableFloatInt2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatInt2CharHashTable copy = new FloatInt2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatInt2CharTable(copy);
    }

    public static FloatInt2CharTable wrap(FloatInt2CharTable target) {
        if (target instanceof ImmutableFloatInt2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatInt2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(float row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(float row, int column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(float row, int column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float row, int column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float row, int column, FloatIntToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatInt2CharTableCursor cursor() {
        FloatInt2CharTableCursor cursor = delegate.cursor();
        return new FloatInt2CharTableCursor() {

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
