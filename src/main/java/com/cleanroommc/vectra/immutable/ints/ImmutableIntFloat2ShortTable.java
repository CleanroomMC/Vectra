/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntFloatShortConsumer;
import com.cleanroommc.vectra.api.function.IntFloatToShortFunction;
import com.cleanroommc.vectra.api.table.ints.IntFloat2ShortTable;
import com.cleanroommc.vectra.api.table.ints.IntFloat2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntFloat2ShortHashTable;

public final class ImmutableIntFloat2ShortTable implements IntFloat2ShortTable, Immutable {

    private static final IntFloat2ShortTable EMPTY = new ImmutableIntFloat2ShortTable(new IntFloat2ShortHashTable());

    private final IntFloat2ShortTable delegate;

    private ImmutableIntFloat2ShortTable(IntFloat2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static IntFloat2ShortTable of() {
        return EMPTY;
    }

    public static IntFloat2ShortTable copyOf(IntFloat2ShortTable source) {
        if (source instanceof ImmutableIntFloat2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntFloat2ShortHashTable copy = new IntFloat2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntFloat2ShortTable(copy);
    }

    public static IntFloat2ShortTable wrap(IntFloat2ShortTable target) {
        if (target instanceof ImmutableIntFloat2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntFloat2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(int row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(int row, float column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(int row, float column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int row, float column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int row, float column, IntFloatToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntFloat2ShortTableCursor cursor() {
        IntFloat2ShortTableCursor cursor = delegate.cursor();
        return new IntFloat2ShortTableCursor() {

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
