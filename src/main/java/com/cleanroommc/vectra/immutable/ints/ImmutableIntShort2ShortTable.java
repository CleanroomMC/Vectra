/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntShortShortConsumer;
import com.cleanroommc.vectra.api.function.IntShortToShortFunction;
import com.cleanroommc.vectra.api.table.ints.IntShort2ShortTable;
import com.cleanroommc.vectra.api.table.ints.IntShort2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntShort2ShortHashTable;

public final class ImmutableIntShort2ShortTable implements IntShort2ShortTable, Immutable {

    private static final IntShort2ShortTable EMPTY = new ImmutableIntShort2ShortTable(new IntShort2ShortHashTable());

    private final IntShort2ShortTable delegate;

    private ImmutableIntShort2ShortTable(IntShort2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static IntShort2ShortTable of() {
        return EMPTY;
    }

    public static IntShort2ShortTable copyOf(IntShort2ShortTable source) {
        if (source instanceof ImmutableIntShort2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntShort2ShortHashTable copy = new IntShort2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntShort2ShortTable(copy);
    }

    public static IntShort2ShortTable wrap(IntShort2ShortTable target) {
        if (target instanceof ImmutableIntShort2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntShort2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(int row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(int row, short column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(int row, short column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int row, short column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int row, short column, IntShortToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntShort2ShortTableCursor cursor() {
        IntShort2ShortTableCursor cursor = delegate.cursor();
        return new IntShort2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
