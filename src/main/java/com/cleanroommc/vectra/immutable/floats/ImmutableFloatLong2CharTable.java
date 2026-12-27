/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatLongCharConsumer;
import com.cleanroommc.vectra.api.function.FloatLongToCharFunction;
import com.cleanroommc.vectra.api.table.floats.FloatLong2CharTable;
import com.cleanroommc.vectra.api.table.floats.FloatLong2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatLong2CharHashTable;

public final class ImmutableFloatLong2CharTable implements FloatLong2CharTable, Immutable {

    private static final FloatLong2CharTable EMPTY = new ImmutableFloatLong2CharTable(new FloatLong2CharHashTable());

    private final FloatLong2CharTable delegate;

    private ImmutableFloatLong2CharTable(FloatLong2CharTable delegate) {
        this.delegate = delegate;
    }

    public static FloatLong2CharTable of() {
        return EMPTY;
    }

    public static FloatLong2CharTable copyOf(FloatLong2CharTable source) {
        if (source instanceof ImmutableFloatLong2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatLong2CharHashTable copy = new FloatLong2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatLong2CharTable(copy);
    }

    public static FloatLong2CharTable wrap(FloatLong2CharTable target) {
        if (target instanceof ImmutableFloatLong2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatLong2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(float row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(float row, long column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(float row, long column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float row, long column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float row, long column, FloatLongToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatLong2CharTableCursor cursor() {
        FloatLong2CharTableCursor cursor = delegate.cursor();
        return new FloatLong2CharTableCursor() {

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
            public long column() {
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
