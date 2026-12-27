/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortShortLongConsumer;
import com.cleanroommc.vectra.api.function.ShortShortToLongFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2LongTable;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortShort2LongHashTable;

public final class ImmutableShortShort2LongTable implements ShortShort2LongTable, Immutable {

    private static final ShortShort2LongTable EMPTY = new ImmutableShortShort2LongTable(new ShortShort2LongHashTable());

    private final ShortShort2LongTable delegate;

    private ImmutableShortShort2LongTable(ShortShort2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ShortShort2LongTable of() {
        return EMPTY;
    }

    public static ShortShort2LongTable copyOf(ShortShort2LongTable source) {
        if (source instanceof ImmutableShortShort2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortShort2LongHashTable copy = new ShortShort2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortShort2LongTable(copy);
    }

    public static ShortShort2LongTable wrap(ShortShort2LongTable target) {
        if (target instanceof ImmutableShortShort2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortShort2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(short row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(short row, short column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(short row, short column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(short row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(short row, short column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(short row, short column, ShortShortToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortShort2LongTableCursor cursor() {
        ShortShort2LongTableCursor cursor = delegate.cursor();
        return new ShortShort2LongTableCursor() {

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
