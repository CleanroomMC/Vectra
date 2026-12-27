/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortIntLongConsumer;
import com.cleanroommc.vectra.api.function.ShortIntToLongFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2LongTable;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortInt2LongHashTable;

public final class ImmutableShortInt2LongTable implements ShortInt2LongTable, Immutable {

    private static final ShortInt2LongTable EMPTY = new ImmutableShortInt2LongTable(new ShortInt2LongHashTable());

    private final ShortInt2LongTable delegate;

    private ImmutableShortInt2LongTable(ShortInt2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ShortInt2LongTable of() {
        return EMPTY;
    }

    public static ShortInt2LongTable copyOf(ShortInt2LongTable source) {
        if (source instanceof ImmutableShortInt2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortInt2LongHashTable copy = new ShortInt2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortInt2LongTable(copy);
    }

    public static ShortInt2LongTable wrap(ShortInt2LongTable target) {
        if (target instanceof ImmutableShortInt2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortInt2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(short row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(short row, int column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(short row, int column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(short row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(short row, int column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(short row, int column, ShortIntToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortInt2LongTableCursor cursor() {
        ShortInt2LongTableCursor cursor = delegate.cursor();
        return new ShortInt2LongTableCursor() {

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
