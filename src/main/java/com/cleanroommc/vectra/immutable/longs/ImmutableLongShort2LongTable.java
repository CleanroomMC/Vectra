/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongShortLongConsumer;
import com.cleanroommc.vectra.api.function.LongShortToLongFunction;
import com.cleanroommc.vectra.api.table.longs.LongShort2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongShort2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongShort2LongHashTable;

public final class ImmutableLongShort2LongTable implements LongShort2LongTable, Immutable {

    private static final LongShort2LongTable EMPTY = new ImmutableLongShort2LongTable(new LongShort2LongHashTable());

    private final LongShort2LongTable delegate;

    private ImmutableLongShort2LongTable(LongShort2LongTable delegate) {
        this.delegate = delegate;
    }

    public static LongShort2LongTable of() {
        return EMPTY;
    }

    public static LongShort2LongTable copyOf(LongShort2LongTable source) {
        if (source instanceof ImmutableLongShort2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongShort2LongHashTable copy = new LongShort2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongShort2LongTable(copy);
    }

    public static LongShort2LongTable wrap(LongShort2LongTable target) {
        if (target instanceof ImmutableLongShort2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongShort2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(long row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(long row, short column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(long row, short column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(long row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(long row, short column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(long row, short column, LongShortToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongShort2LongTableCursor cursor() {
        LongShort2LongTableCursor cursor = delegate.cursor();
        return new LongShort2LongTableCursor() {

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
