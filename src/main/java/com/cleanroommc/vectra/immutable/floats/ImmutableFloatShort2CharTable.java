/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortCharConsumer;
import com.cleanroommc.vectra.api.function.FloatShortToCharFunction;
import com.cleanroommc.vectra.api.table.floats.FloatShort2CharTable;
import com.cleanroommc.vectra.api.table.floats.FloatShort2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatShort2CharHashTable;

public final class ImmutableFloatShort2CharTable implements FloatShort2CharTable, Immutable {

    private static final FloatShort2CharTable EMPTY = new ImmutableFloatShort2CharTable(new FloatShort2CharHashTable());

    private final FloatShort2CharTable delegate;

    private ImmutableFloatShort2CharTable(FloatShort2CharTable delegate) {
        this.delegate = delegate;
    }

    public static FloatShort2CharTable of() {
        return EMPTY;
    }

    public static FloatShort2CharTable copyOf(FloatShort2CharTable source) {
        if (source instanceof ImmutableFloatShort2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatShort2CharHashTable copy = new FloatShort2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatShort2CharTable(copy);
    }

    public static FloatShort2CharTable wrap(FloatShort2CharTable target) {
        if (target instanceof ImmutableFloatShort2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatShort2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(float row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(float row, short column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(float row, short column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float row, short column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float row, short column, FloatShortToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatShort2CharTableCursor cursor() {
        FloatShort2CharTableCursor cursor = delegate.cursor();
        return new FloatShort2CharTableCursor() {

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
            public short column() {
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
