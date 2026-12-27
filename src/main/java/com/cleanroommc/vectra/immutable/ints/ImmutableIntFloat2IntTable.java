/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntFloatIntConsumer;
import com.cleanroommc.vectra.api.function.IntFloatToIntFunction;
import com.cleanroommc.vectra.api.table.ints.IntFloat2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntFloat2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntFloat2IntHashTable;

public final class ImmutableIntFloat2IntTable implements IntFloat2IntTable, Immutable {

    private static final IntFloat2IntTable EMPTY = new ImmutableIntFloat2IntTable(new IntFloat2IntHashTable());

    private final IntFloat2IntTable delegate;

    private ImmutableIntFloat2IntTable(IntFloat2IntTable delegate) {
        this.delegate = delegate;
    }

    public static IntFloat2IntTable of() {
        return EMPTY;
    }

    public static IntFloat2IntTable copyOf(IntFloat2IntTable source) {
        if (source instanceof ImmutableIntFloat2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntFloat2IntHashTable copy = new IntFloat2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntFloat2IntTable(copy);
    }

    public static IntFloat2IntTable wrap(IntFloat2IntTable target) {
        if (target instanceof ImmutableIntFloat2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntFloat2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(int row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(int row, float column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(int row, float column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(int row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(int row, float column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(int row, float column, IntFloatToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntFloat2IntTableCursor cursor() {
        IntFloat2IntTableCursor cursor = delegate.cursor();
        return new IntFloat2IntTableCursor() {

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
            public int row() {
                return cursor.row();
            }

            @Override
            public float column() {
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
