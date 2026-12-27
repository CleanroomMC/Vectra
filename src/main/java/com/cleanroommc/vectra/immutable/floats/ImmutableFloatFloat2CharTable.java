/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatFloatCharConsumer;
import com.cleanroommc.vectra.api.function.FloatFloatToCharFunction;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2CharTable;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatFloat2CharHashTable;

public final class ImmutableFloatFloat2CharTable implements FloatFloat2CharTable, Immutable {

    private static final FloatFloat2CharTable EMPTY = new ImmutableFloatFloat2CharTable(new FloatFloat2CharHashTable());

    private final FloatFloat2CharTable delegate;

    private ImmutableFloatFloat2CharTable(FloatFloat2CharTable delegate) {
        this.delegate = delegate;
    }

    public static FloatFloat2CharTable of() {
        return EMPTY;
    }

    public static FloatFloat2CharTable copyOf(FloatFloat2CharTable source) {
        if (source instanceof ImmutableFloatFloat2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatFloat2CharHashTable copy = new FloatFloat2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatFloat2CharTable(copy);
    }

    public static FloatFloat2CharTable wrap(FloatFloat2CharTable target) {
        if (target instanceof ImmutableFloatFloat2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatFloat2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(float row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(float row, float column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(float row, float column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float row, float column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float row, float column, FloatFloatToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatFloat2CharTableCursor cursor() {
        FloatFloat2CharTableCursor cursor = delegate.cursor();
        return new FloatFloat2CharTableCursor() {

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
