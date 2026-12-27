/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongLongConsumer;
import com.cleanroommc.vectra.api.function.ShortLongToLongFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2LongTable;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortLong2LongHashTable;

public final class ImmutableShortLong2LongTable implements ShortLong2LongTable, Immutable {

    private static final ShortLong2LongTable EMPTY = new ImmutableShortLong2LongTable(new ShortLong2LongHashTable());

    private final ShortLong2LongTable delegate;

    private ImmutableShortLong2LongTable(ShortLong2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ShortLong2LongTable of() {
        return EMPTY;
    }

    public static ShortLong2LongTable copyOf(ShortLong2LongTable source) {
        if (source instanceof ImmutableShortLong2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortLong2LongHashTable copy = new ShortLong2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortLong2LongTable(copy);
    }

    public static ShortLong2LongTable wrap(ShortLong2LongTable target) {
        if (target instanceof ImmutableShortLong2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortLong2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(short row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(short row, long column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(short row, long column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(short row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(short row, long column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(short row, long column, ShortLongToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortLong2LongTableCursor cursor() {
        ShortLong2LongTableCursor cursor = delegate.cursor();
        return new ShortLong2LongTableCursor() {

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
            public short row() {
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
