/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatByteIntConsumer;
import com.cleanroommc.vectra.api.function.FloatByteToIntFunction;
import com.cleanroommc.vectra.api.table.floats.FloatByte2IntTable;
import com.cleanroommc.vectra.api.table.floats.FloatByte2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatByte2IntHashTable;

public final class ImmutableFloatByte2IntTable implements FloatByte2IntTable, Immutable {

    private static final FloatByte2IntTable EMPTY = new ImmutableFloatByte2IntTable(new FloatByte2IntHashTable());

    private final FloatByte2IntTable delegate;

    private ImmutableFloatByte2IntTable(FloatByte2IntTable delegate) {
        this.delegate = delegate;
    }

    public static FloatByte2IntTable of() {
        return EMPTY;
    }

    public static FloatByte2IntTable copyOf(FloatByte2IntTable source) {
        if (source instanceof ImmutableFloatByte2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatByte2IntHashTable copy = new FloatByte2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatByte2IntTable(copy);
    }

    public static FloatByte2IntTable wrap(FloatByte2IntTable target) {
        if (target instanceof ImmutableFloatByte2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatByte2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(float row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(float row, byte column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(float row, byte column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(float row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(float row, byte column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(float row, byte column, FloatByteToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatByte2IntTableCursor cursor() {
        FloatByte2IntTableCursor cursor = delegate.cursor();
        return new FloatByte2IntTableCursor() {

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
