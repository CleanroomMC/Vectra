/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongCharLongConsumer;
import com.cleanroommc.vectra.api.function.LongCharToLongFunction;
import com.cleanroommc.vectra.api.table.longs.LongChar2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongChar2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongChar2LongHashTable;

public final class ImmutableLongChar2LongTable implements LongChar2LongTable, Immutable {

    private static final LongChar2LongTable EMPTY = new ImmutableLongChar2LongTable(new LongChar2LongHashTable());

    private final LongChar2LongTable delegate;

    private ImmutableLongChar2LongTable(LongChar2LongTable delegate) {
        this.delegate = delegate;
    }

    public static LongChar2LongTable of() {
        return EMPTY;
    }

    public static LongChar2LongTable copyOf(LongChar2LongTable source) {
        if (source instanceof ImmutableLongChar2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongChar2LongHashTable copy = new LongChar2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongChar2LongTable(copy);
    }

    public static LongChar2LongTable wrap(LongChar2LongTable target) {
        if (target instanceof ImmutableLongChar2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongChar2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(long row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(long row, char column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(long row, char column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(long row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(long row, char column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(long row, char column, LongCharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongChar2LongTableCursor cursor() {
        LongChar2LongTableCursor cursor = delegate.cursor();
        return new LongChar2LongTableCursor() {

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
