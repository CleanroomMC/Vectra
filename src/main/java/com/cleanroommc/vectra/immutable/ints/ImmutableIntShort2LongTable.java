/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntShortLongConsumer;
import com.cleanroommc.vectra.api.function.IntShortToLongFunction;
import com.cleanroommc.vectra.api.table.ints.IntShort2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntShort2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntShort2LongHashTable;

public final class ImmutableIntShort2LongTable implements IntShort2LongTable, Immutable {

    private static final IntShort2LongTable EMPTY = new ImmutableIntShort2LongTable(new IntShort2LongHashTable());

    private final IntShort2LongTable delegate;

    private ImmutableIntShort2LongTable(IntShort2LongTable delegate) {
        this.delegate = delegate;
    }

    public static IntShort2LongTable of() {
        return EMPTY;
    }

    public static IntShort2LongTable copyOf(IntShort2LongTable source) {
        if (source instanceof ImmutableIntShort2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntShort2LongHashTable copy = new IntShort2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntShort2LongTable(copy);
    }

    public static IntShort2LongTable wrap(IntShort2LongTable target) {
        if (target instanceof ImmutableIntShort2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntShort2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(int row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(int row, short column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(int row, short column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int row, short column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int row, short column, IntShortToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntShort2LongTableCursor cursor() {
        IntShort2LongTableCursor cursor = delegate.cursor();
        return new IntShort2LongTableCursor() {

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
            public short column() {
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
