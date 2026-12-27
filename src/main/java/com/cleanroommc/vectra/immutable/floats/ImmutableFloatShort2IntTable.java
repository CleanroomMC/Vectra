/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortIntConsumer;
import com.cleanroommc.vectra.api.function.FloatShortToIntFunction;
import com.cleanroommc.vectra.api.table.floats.FloatShort2IntTable;
import com.cleanroommc.vectra.api.table.floats.FloatShort2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatShort2IntHashTable;

public final class ImmutableFloatShort2IntTable implements FloatShort2IntTable, Immutable {

    private static final FloatShort2IntTable EMPTY = new ImmutableFloatShort2IntTable(new FloatShort2IntHashTable());

    private final FloatShort2IntTable delegate;

    private ImmutableFloatShort2IntTable(FloatShort2IntTable delegate) {
        this.delegate = delegate;
    }

    public static FloatShort2IntTable of() {
        return EMPTY;
    }

    public static FloatShort2IntTable copyOf(FloatShort2IntTable source) {
        if (source instanceof ImmutableFloatShort2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatShort2IntHashTable copy = new FloatShort2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatShort2IntTable(copy);
    }

    public static FloatShort2IntTable wrap(FloatShort2IntTable target) {
        if (target instanceof ImmutableFloatShort2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatShort2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(float row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(float row, short column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(float row, short column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(float row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(float row, short column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(float row, short column, FloatShortToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public FloatShort2IntTableCursor cursor() {
        FloatShort2IntTableCursor cursor = delegate.cursor();
        return new FloatShort2IntTableCursor() {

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
