/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatCharShortConsumer;
import com.cleanroommc.vectra.api.function.FloatCharToShortFunction;
import com.cleanroommc.vectra.api.table.floats.FloatChar2ShortTable;
import com.cleanroommc.vectra.api.table.floats.FloatChar2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatChar2ShortHashTable;

public final class ImmutableFloatChar2ShortTable implements FloatChar2ShortTable, Immutable {

    private static final FloatChar2ShortTable EMPTY = new ImmutableFloatChar2ShortTable(new FloatChar2ShortHashTable());

    private final FloatChar2ShortTable delegate;

    private ImmutableFloatChar2ShortTable(FloatChar2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static FloatChar2ShortTable of() {
        return EMPTY;
    }

    public static FloatChar2ShortTable copyOf(FloatChar2ShortTable source) {
        if (source instanceof ImmutableFloatChar2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatChar2ShortHashTable copy = new FloatChar2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatChar2ShortTable(copy);
    }

    public static FloatChar2ShortTable wrap(FloatChar2ShortTable target) {
        if (target instanceof ImmutableFloatChar2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatChar2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(float row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(float row, char column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(float row, char column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(float row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(float row, char column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(float row, char column, FloatCharToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatChar2ShortTableCursor cursor() {
        FloatChar2ShortTableCursor cursor = delegate.cursor();
        return new FloatChar2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
