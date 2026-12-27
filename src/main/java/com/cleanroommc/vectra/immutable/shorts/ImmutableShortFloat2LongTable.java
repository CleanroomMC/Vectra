/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFloatLongConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatToLongFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2LongTable;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortFloat2LongHashTable;

public final class ImmutableShortFloat2LongTable implements ShortFloat2LongTable, Immutable {

    private static final ShortFloat2LongTable EMPTY = new ImmutableShortFloat2LongTable(new ShortFloat2LongHashTable());

    private final ShortFloat2LongTable delegate;

    private ImmutableShortFloat2LongTable(ShortFloat2LongTable delegate) {
        this.delegate = delegate;
    }

    public static ShortFloat2LongTable of() {
        return EMPTY;
    }

    public static ShortFloat2LongTable copyOf(ShortFloat2LongTable source) {
        if (source instanceof ImmutableShortFloat2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortFloat2LongHashTable copy = new ShortFloat2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortFloat2LongTable(copy);
    }

    public static ShortFloat2LongTable wrap(ShortFloat2LongTable target) {
        if (target instanceof ImmutableShortFloat2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortFloat2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(short row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(short row, float column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(short row, float column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(short row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(short row, float column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(short row, float column, ShortFloatToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortFloat2LongTableCursor cursor() {
        ShortFloat2LongTableCursor cursor = delegate.cursor();
        return new ShortFloat2LongTableCursor() {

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
