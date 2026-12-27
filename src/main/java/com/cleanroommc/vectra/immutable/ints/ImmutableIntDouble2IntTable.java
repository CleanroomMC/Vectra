/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleIntConsumer;
import com.cleanroommc.vectra.api.function.IntDoubleToIntFunction;
import com.cleanroommc.vectra.api.table.ints.IntDouble2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntDouble2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntDouble2IntHashTable;

public final class ImmutableIntDouble2IntTable implements IntDouble2IntTable, Immutable {

    private static final IntDouble2IntTable EMPTY = new ImmutableIntDouble2IntTable(new IntDouble2IntHashTable());

    private final IntDouble2IntTable delegate;

    private ImmutableIntDouble2IntTable(IntDouble2IntTable delegate) {
        this.delegate = delegate;
    }

    public static IntDouble2IntTable of() {
        return EMPTY;
    }

    public static IntDouble2IntTable copyOf(IntDouble2IntTable source) {
        if (source instanceof ImmutableIntDouble2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntDouble2IntHashTable copy = new IntDouble2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntDouble2IntTable(copy);
    }

    public static IntDouble2IntTable wrap(IntDouble2IntTable target) {
        if (target instanceof ImmutableIntDouble2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntDouble2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(int row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(int row, double column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(int row, double column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(int row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(int row, double column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(int row, double column, IntDoubleToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntDouble2IntTableCursor cursor() {
        IntDouble2IntTableCursor cursor = delegate.cursor();
        return new IntDouble2IntTableCursor() {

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
            public double column() {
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
