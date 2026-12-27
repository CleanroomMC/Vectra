/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatByteCharConsumer;
import com.cleanroommc.vectra.api.function.FloatByteToCharFunction;
import com.cleanroommc.vectra.api.table.floats.FloatByte2CharTable;
import com.cleanroommc.vectra.api.table.floats.FloatByte2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatByte2CharHashTable;

public final class ImmutableFloatByte2CharTable implements FloatByte2CharTable, Immutable {

    private static final FloatByte2CharTable EMPTY = new ImmutableFloatByte2CharTable(new FloatByte2CharHashTable());

    private final FloatByte2CharTable delegate;

    private ImmutableFloatByte2CharTable(FloatByte2CharTable delegate) {
        this.delegate = delegate;
    }

    public static FloatByte2CharTable of() {
        return EMPTY;
    }

    public static FloatByte2CharTable copyOf(FloatByte2CharTable source) {
        if (source instanceof ImmutableFloatByte2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatByte2CharHashTable copy = new FloatByte2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatByte2CharTable(copy);
    }

    public static FloatByte2CharTable wrap(FloatByte2CharTable target) {
        if (target instanceof ImmutableFloatByte2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatByte2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(float row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(float row, byte column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(float row, byte column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float row, byte column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float row, byte column, FloatByteToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatByte2CharTableCursor cursor() {
        FloatByte2CharTableCursor cursor = delegate.cursor();
        return new FloatByte2CharTableCursor() {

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
            public byte column() {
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
