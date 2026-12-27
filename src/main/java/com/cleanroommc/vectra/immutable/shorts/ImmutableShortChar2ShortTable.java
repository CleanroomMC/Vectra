/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortCharShortConsumer;
import com.cleanroommc.vectra.api.function.ShortCharToShortFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2ShortTable;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortChar2ShortHashTable;

public final class ImmutableShortChar2ShortTable implements ShortChar2ShortTable, Immutable {

    private static final ShortChar2ShortTable EMPTY = new ImmutableShortChar2ShortTable(new ShortChar2ShortHashTable());

    private final ShortChar2ShortTable delegate;

    private ImmutableShortChar2ShortTable(ShortChar2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ShortChar2ShortTable of() {
        return EMPTY;
    }

    public static ShortChar2ShortTable copyOf(ShortChar2ShortTable source) {
        if (source instanceof ImmutableShortChar2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortChar2ShortHashTable copy = new ShortChar2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortChar2ShortTable(copy);
    }

    public static ShortChar2ShortTable wrap(ShortChar2ShortTable target) {
        if (target instanceof ImmutableShortChar2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortChar2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(short row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(short row, char column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(short row, char column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short row, char column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short row, char column, ShortCharToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortChar2ShortTableCursor cursor() {
        ShortChar2ShortTableCursor cursor = delegate.cursor();
        return new ShortChar2ShortTableCursor() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
