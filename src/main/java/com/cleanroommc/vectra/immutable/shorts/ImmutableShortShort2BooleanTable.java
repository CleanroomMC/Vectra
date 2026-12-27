/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortShortToBooleanFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2BooleanTable;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortShort2BooleanHashTable;

public final class ImmutableShortShort2BooleanTable implements ShortShort2BooleanTable, Immutable {

    private static final ShortShort2BooleanTable EMPTY = new ImmutableShortShort2BooleanTable(new ShortShort2BooleanHashTable());

    private final ShortShort2BooleanTable delegate;

    private ImmutableShortShort2BooleanTable(ShortShort2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ShortShort2BooleanTable of() {
        return EMPTY;
    }

    public static ShortShort2BooleanTable copyOf(ShortShort2BooleanTable source) {
        if (source instanceof ImmutableShortShort2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortShort2BooleanHashTable copy = new ShortShort2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortShort2BooleanTable(copy);
    }

    public static ShortShort2BooleanTable wrap(ShortShort2BooleanTable target) {
        if (target instanceof ImmutableShortShort2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortShort2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(short row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(short row, short column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(short row, short column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short row, short column, ShortShortToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortShort2BooleanTableCursor cursor() {
        ShortShort2BooleanTableCursor cursor = delegate.cursor();
        return new ShortShort2BooleanTableCursor() {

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
