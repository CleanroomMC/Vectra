/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleLongConsumer;
import com.cleanroommc.vectra.api.function.ShortDoubleToLongFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2LongTable;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortDouble2LongHashTable;

public final class ImmutableShortDouble2LongTable implements ShortDouble2LongTable, Immutable {

    private static final ShortDouble2LongTable EMPTY = new ImmutableShortDouble2LongTable(new ShortDouble2LongHashTable());

    private final ShortDouble2LongTable delegate;

    private ImmutableShortDouble2LongTable(ShortDouble2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ShortDouble2LongTable of() {
        return EMPTY;
    }

    public static ShortDouble2LongTable copyOf(ShortDouble2LongTable source) {
        if (source instanceof ImmutableShortDouble2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortDouble2LongHashTable copy = new ShortDouble2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortDouble2LongTable(copy);
    }

    public static ShortDouble2LongTable wrap(ShortDouble2LongTable target) {
        if (target instanceof ImmutableShortDouble2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortDouble2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(short row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(short row, double column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(short row, double column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(short row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(short row, double column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(short row, double column, ShortDoubleToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortDouble2LongTableCursor cursor() {
        ShortDouble2LongTableCursor cursor = delegate.cursor();
        return new ShortDouble2LongTableCursor() {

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
            public double column() {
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
