/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntCharLongConsumer;
import com.cleanroommc.vectra.api.function.IntCharToLongFunction;
import com.cleanroommc.vectra.api.table.ints.IntChar2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntChar2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntChar2LongHashTable;

public final class ImmutableIntChar2LongTable implements IntChar2LongTable, Immutable {

    private static final IntChar2LongTable EMPTY = new ImmutableIntChar2LongTable(new IntChar2LongHashTable());

    private final IntChar2LongTable delegate;

    private ImmutableIntChar2LongTable(IntChar2LongTable delegate) {
        this.delegate = delegate;
    }

    public static IntChar2LongTable of() {
        return EMPTY;
    }

    public static IntChar2LongTable copyOf(IntChar2LongTable source) {
        if (source instanceof ImmutableIntChar2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntChar2LongHashTable copy = new IntChar2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntChar2LongTable(copy);
    }

    public static IntChar2LongTable wrap(IntChar2LongTable target) {
        if (target instanceof ImmutableIntChar2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntChar2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(int row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(int row, char column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(int row, char column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int row, char column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int row, char column, IntCharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntChar2LongTableCursor cursor() {
        IntChar2LongTableCursor cursor = delegate.cursor();
        return new IntChar2LongTableCursor() {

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
            public char column() {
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
