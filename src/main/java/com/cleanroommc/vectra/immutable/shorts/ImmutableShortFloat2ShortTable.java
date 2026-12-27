/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFloatShortConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatToShortFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2ShortTable;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortFloat2ShortHashTable;

public final class ImmutableShortFloat2ShortTable implements ShortFloat2ShortTable, Immutable {

    private static final ShortFloat2ShortTable EMPTY = new ImmutableShortFloat2ShortTable(new ShortFloat2ShortHashTable());

    private final ShortFloat2ShortTable delegate;

    private ImmutableShortFloat2ShortTable(ShortFloat2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ShortFloat2ShortTable of() {
        return EMPTY;
    }

    public static ShortFloat2ShortTable copyOf(ShortFloat2ShortTable source) {
        if (source instanceof ImmutableShortFloat2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortFloat2ShortHashTable copy = new ShortFloat2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortFloat2ShortTable(copy);
    }

    public static ShortFloat2ShortTable wrap(ShortFloat2ShortTable target) {
        if (target instanceof ImmutableShortFloat2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortFloat2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(short row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(short row, float column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(short row, float column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short row, float column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short row, float column, ShortFloatToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortFloat2ShortTableCursor cursor() {
        ShortFloat2ShortTableCursor cursor = delegate.cursor();
        return new ShortFloat2ShortTableCursor() {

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
