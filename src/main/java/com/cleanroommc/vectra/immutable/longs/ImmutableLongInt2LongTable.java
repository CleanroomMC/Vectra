/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongIntLongConsumer;
import com.cleanroommc.vectra.api.function.LongIntToLongFunction;
import com.cleanroommc.vectra.api.table.longs.LongInt2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongInt2LongHashTable;

public final class ImmutableLongInt2LongTable implements LongInt2LongTable, Immutable {

    private static final LongInt2LongTable EMPTY = new ImmutableLongInt2LongTable(new LongInt2LongHashTable());

    private final LongInt2LongTable delegate;

    private ImmutableLongInt2LongTable(LongInt2LongTable delegate) {
        this.delegate = delegate;
    }

    public static LongInt2LongTable of() {
        return EMPTY;
    }

    public static LongInt2LongTable copyOf(LongInt2LongTable source) {
        if (source instanceof ImmutableLongInt2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongInt2LongHashTable copy = new LongInt2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongInt2LongTable(copy);
    }

    public static LongInt2LongTable wrap(LongInt2LongTable target) {
        if (target instanceof ImmutableLongInt2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongInt2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(long row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(long row, int column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(long row, int column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(long row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(long row, int column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(long row, int column, LongIntToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongInt2LongTableCursor cursor() {
        LongInt2LongTableCursor cursor = delegate.cursor();
        return new LongInt2LongTableCursor() {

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
            public int column() {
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
