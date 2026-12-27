/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortLongToBooleanFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2BooleanTable;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortLong2BooleanHashTable;

public final class ImmutableShortLong2BooleanTable implements ShortLong2BooleanTable, Immutable {

    private static final ShortLong2BooleanTable EMPTY = new ImmutableShortLong2BooleanTable(new ShortLong2BooleanHashTable());

    private final ShortLong2BooleanTable delegate;

    private ImmutableShortLong2BooleanTable(ShortLong2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ShortLong2BooleanTable of() {
        return EMPTY;
    }

    public static ShortLong2BooleanTable copyOf(ShortLong2BooleanTable source) {
        if (source instanceof ImmutableShortLong2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortLong2BooleanHashTable copy = new ShortLong2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortLong2BooleanTable(copy);
    }

    public static ShortLong2BooleanTable wrap(ShortLong2BooleanTable target) {
        if (target instanceof ImmutableShortLong2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortLong2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(short row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(short row, long column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(short row, long column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short row, long column, ShortLongToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortLong2BooleanTableCursor cursor() {
        ShortLong2BooleanTableCursor cursor = delegate.cursor();
        return new ShortLong2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
