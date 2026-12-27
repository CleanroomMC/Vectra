/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongIntConsumer;
import com.cleanroommc.vectra.api.function.IntLongToIntFunction;
import com.cleanroommc.vectra.api.table.ints.IntLong2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntLong2IntHashTable;

public final class ImmutableIntLong2IntTable implements IntLong2IntTable, Immutable {

    private static final IntLong2IntTable EMPTY = new ImmutableIntLong2IntTable(new IntLong2IntHashTable());

    private final IntLong2IntTable delegate;

    private ImmutableIntLong2IntTable(IntLong2IntTable delegate) {
        this.delegate = delegate;
    }

    public static IntLong2IntTable of() {
        return EMPTY;
    }

    public static IntLong2IntTable copyOf(IntLong2IntTable source) {
        if (source instanceof ImmutableIntLong2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntLong2IntHashTable copy = new IntLong2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntLong2IntTable(copy);
    }

    public static IntLong2IntTable wrap(IntLong2IntTable target) {
        if (target instanceof ImmutableIntLong2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntLong2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(int row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(int row, long column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(int row, long column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(int row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(int row, long column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(int row, long column, IntLongToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntLong2IntTableCursor cursor() {
        IntLong2IntTableCursor cursor = delegate.cursor();
        return new IntLong2IntTableCursor() {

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
