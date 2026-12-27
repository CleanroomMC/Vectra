/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongLongLongConsumer;
import com.cleanroommc.vectra.api.table.longs.LongLong2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongLong2LongHashTable;

import java.util.function.LongBinaryOperator;

public final class ImmutableLongLong2LongTable implements LongLong2LongTable, Immutable {

    private static final LongLong2LongTable EMPTY = new ImmutableLongLong2LongTable(new LongLong2LongHashTable());

    private final LongLong2LongTable delegate;

    private ImmutableLongLong2LongTable(LongLong2LongTable delegate) {
        this.delegate = delegate;
    }

    public static LongLong2LongTable of() {
        return EMPTY;
    }

    public static LongLong2LongTable copyOf(LongLong2LongTable source) {
        if (source instanceof ImmutableLongLong2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongLong2LongHashTable copy = new LongLong2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongLong2LongTable(copy);
    }

    public static LongLong2LongTable wrap(LongLong2LongTable target) {
        if (target instanceof ImmutableLongLong2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongLong2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(long row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(long row, long column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(long row, long column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(long row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(long row, long column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(long row, long column, LongBinaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongLong2LongTableCursor cursor() {
        LongLong2LongTableCursor cursor = delegate.cursor();
        return new LongLong2LongTableCursor() {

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
