/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntFloatLongConsumer;
import com.cleanroommc.vectra.api.function.IntFloatToLongFunction;
import com.cleanroommc.vectra.api.table.ints.IntFloat2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntFloat2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntFloat2LongHashTable;

public final class ImmutableIntFloat2LongTable implements IntFloat2LongTable, Immutable {

    private static final IntFloat2LongTable EMPTY = new ImmutableIntFloat2LongTable(new IntFloat2LongHashTable());

    private final IntFloat2LongTable delegate;

    private ImmutableIntFloat2LongTable(IntFloat2LongTable delegate) {
        this.delegate = delegate;
    }

    public static IntFloat2LongTable of() {
        return EMPTY;
    }

    public static IntFloat2LongTable copyOf(IntFloat2LongTable source) {
        if (source instanceof ImmutableIntFloat2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntFloat2LongHashTable copy = new IntFloat2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntFloat2LongTable(copy);
    }

    public static IntFloat2LongTable wrap(IntFloat2LongTable target) {
        if (target instanceof ImmutableIntFloat2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntFloat2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(int row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(int row, float column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(int row, float column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int row, float column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int row, float column, IntFloatToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntFloat2LongTableCursor cursor() {
        IntFloat2LongTableCursor cursor = delegate.cursor();
        return new IntFloat2LongTableCursor() {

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
