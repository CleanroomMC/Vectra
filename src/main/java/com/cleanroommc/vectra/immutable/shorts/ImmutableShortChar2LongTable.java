/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortCharLongConsumer;
import com.cleanroommc.vectra.api.function.ShortCharToLongFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2LongTable;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortChar2LongHashTable;

public final class ImmutableShortChar2LongTable implements ShortChar2LongTable, Immutable {

    private static final ShortChar2LongTable EMPTY = new ImmutableShortChar2LongTable(new ShortChar2LongHashTable());

    private final ShortChar2LongTable delegate;

    private ImmutableShortChar2LongTable(ShortChar2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ShortChar2LongTable of() {
        return EMPTY;
    }

    public static ShortChar2LongTable copyOf(ShortChar2LongTable source) {
        if (source instanceof ImmutableShortChar2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortChar2LongHashTable copy = new ShortChar2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortChar2LongTable(copy);
    }

    public static ShortChar2LongTable wrap(ShortChar2LongTable target) {
        if (target instanceof ImmutableShortChar2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortChar2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(short row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(short row, char column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(short row, char column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(short row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(short row, char column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(short row, char column, ShortCharToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortChar2LongTableCursor cursor() {
        ShortChar2LongTableCursor cursor = delegate.cursor();
        return new ShortChar2LongTableCursor() {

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
