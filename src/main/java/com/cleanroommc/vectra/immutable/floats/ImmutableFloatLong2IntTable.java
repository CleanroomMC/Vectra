/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatLongIntConsumer;
import com.cleanroommc.vectra.api.function.FloatLongToIntFunction;
import com.cleanroommc.vectra.api.table.floats.FloatLong2IntTable;
import com.cleanroommc.vectra.api.table.floats.FloatLong2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatLong2IntHashTable;

public final class ImmutableFloatLong2IntTable implements FloatLong2IntTable, Immutable {

    private static final FloatLong2IntTable EMPTY = new ImmutableFloatLong2IntTable(new FloatLong2IntHashTable());

    private final FloatLong2IntTable delegate;

    private ImmutableFloatLong2IntTable(FloatLong2IntTable delegate) {
        this.delegate = delegate;
    }

    public static FloatLong2IntTable of() {
        return EMPTY;
    }

    public static FloatLong2IntTable copyOf(FloatLong2IntTable source) {
        if (source instanceof ImmutableFloatLong2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatLong2IntHashTable copy = new FloatLong2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatLong2IntTable(copy);
    }

    public static FloatLong2IntTable wrap(FloatLong2IntTable target) {
        if (target instanceof ImmutableFloatLong2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatLong2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(float row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(float row, long column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(float row, long column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(float row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(float row, long column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(float row, long column, FloatLongToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatLong2IntTableCursor cursor() {
        FloatLong2IntTableCursor cursor = delegate.cursor();
        return new FloatLong2IntTableCursor() {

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
