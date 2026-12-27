/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortBinaryOperator;
import com.cleanroommc.vectra.api.function.ShortShortShortConsumer;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2ShortTable;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortShort2ShortHashTable;

public final class ImmutableShortShort2ShortTable implements ShortShort2ShortTable, Immutable {

    private static final ShortShort2ShortTable EMPTY = new ImmutableShortShort2ShortTable(new ShortShort2ShortHashTable());

    private final ShortShort2ShortTable delegate;

    private ImmutableShortShort2ShortTable(ShortShort2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ShortShort2ShortTable of() {
        return EMPTY;
    }

    public static ShortShort2ShortTable copyOf(ShortShort2ShortTable source) {
        if (source instanceof ImmutableShortShort2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortShort2ShortHashTable copy = new ShortShort2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortShort2ShortTable(copy);
    }

    public static ShortShort2ShortTable wrap(ShortShort2ShortTable target) {
        if (target instanceof ImmutableShortShort2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortShort2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(short row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(short row, short column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(short row, short column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short row, short column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short row, short column, ShortBinaryOperator mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortShort2ShortTableCursor cursor() {
        ShortShort2ShortTableCursor cursor = delegate.cursor();
        return new ShortShort2ShortTableCursor() {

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
