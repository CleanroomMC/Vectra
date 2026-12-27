/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongLongConsumer;
import com.cleanroommc.vectra.api.function.IntLongToLongFunction;
import com.cleanroommc.vectra.api.table.ints.IntLong2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntLong2LongHashTable;

public final class ImmutableIntLong2LongTable implements IntLong2LongTable, Immutable {

    private static final IntLong2LongTable EMPTY = new ImmutableIntLong2LongTable(new IntLong2LongHashTable());

    private final IntLong2LongTable delegate;

    private ImmutableIntLong2LongTable(IntLong2LongTable delegate) {
        this.delegate = delegate;
    }

    public static IntLong2LongTable of() {
        return EMPTY;
    }

    public static IntLong2LongTable copyOf(IntLong2LongTable source) {
        if (source instanceof ImmutableIntLong2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntLong2LongHashTable copy = new IntLong2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntLong2LongTable(copy);
    }

    public static IntLong2LongTable wrap(IntLong2LongTable target) {
        if (target instanceof ImmutableIntLong2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntLong2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(int row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(int row, long column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(int row, long column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int row, long column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int row, long column, IntLongToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntLong2LongTableCursor cursor() {
        IntLong2LongTableCursor cursor = delegate.cursor();
        return new IntLong2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
