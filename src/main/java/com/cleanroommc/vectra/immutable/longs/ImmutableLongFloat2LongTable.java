/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongFloatLongConsumer;
import com.cleanroommc.vectra.api.function.LongFloatToLongFunction;
import com.cleanroommc.vectra.api.table.longs.LongFloat2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongFloat2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongFloat2LongHashTable;

public final class ImmutableLongFloat2LongTable implements LongFloat2LongTable, Immutable {

    private static final LongFloat2LongTable EMPTY = new ImmutableLongFloat2LongTable(new LongFloat2LongHashTable());

    private final LongFloat2LongTable delegate;

    private ImmutableLongFloat2LongTable(LongFloat2LongTable delegate) {
        this.delegate = delegate;
    }

    public static LongFloat2LongTable of() {
        return EMPTY;
    }

    public static LongFloat2LongTable copyOf(LongFloat2LongTable source) {
        if (source instanceof ImmutableLongFloat2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongFloat2LongHashTable copy = new LongFloat2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongFloat2LongTable(copy);
    }

    public static LongFloat2LongTable wrap(LongFloat2LongTable target) {
        if (target instanceof ImmutableLongFloat2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongFloat2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(long row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(long row, float column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(long row, float column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(long row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(long row, float column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(long row, float column, LongFloatToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongFloat2LongTableCursor cursor() {
        LongFloat2LongTableCursor cursor = delegate.cursor();
        return new LongFloat2LongTableCursor() {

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
            public long row() {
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
