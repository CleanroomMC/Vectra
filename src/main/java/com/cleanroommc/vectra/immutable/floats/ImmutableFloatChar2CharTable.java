/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatCharCharConsumer;
import com.cleanroommc.vectra.api.function.FloatCharToCharFunction;
import com.cleanroommc.vectra.api.table.floats.FloatChar2CharTable;
import com.cleanroommc.vectra.api.table.floats.FloatChar2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatChar2CharHashTable;

public final class ImmutableFloatChar2CharTable implements FloatChar2CharTable, Immutable {

    private static final FloatChar2CharTable EMPTY = new ImmutableFloatChar2CharTable(new FloatChar2CharHashTable());

    private final FloatChar2CharTable delegate;

    private ImmutableFloatChar2CharTable(FloatChar2CharTable delegate) {
        this.delegate = delegate;
    }

    public static FloatChar2CharTable of() {
        return EMPTY;
    }

    public static FloatChar2CharTable copyOf(FloatChar2CharTable source) {
        if (source instanceof ImmutableFloatChar2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatChar2CharHashTable copy = new FloatChar2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatChar2CharTable(copy);
    }

    public static FloatChar2CharTable wrap(FloatChar2CharTable target) {
        if (target instanceof ImmutableFloatChar2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatChar2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(float row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(float row, char column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(float row, char column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float row, char column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float row, char column, FloatCharToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatChar2CharTableCursor cursor() {
        FloatChar2CharTableCursor cursor = delegate.cursor();
        return new FloatChar2CharTableCursor() {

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
