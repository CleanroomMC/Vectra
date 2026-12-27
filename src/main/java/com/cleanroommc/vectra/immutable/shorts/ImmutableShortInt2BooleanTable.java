/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortIntToBooleanFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2BooleanTable;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortInt2BooleanHashTable;

public final class ImmutableShortInt2BooleanTable implements ShortInt2BooleanTable, Immutable {

    private static final ShortInt2BooleanTable EMPTY = new ImmutableShortInt2BooleanTable(new ShortInt2BooleanHashTable());

    private final ShortInt2BooleanTable delegate;

    private ImmutableShortInt2BooleanTable(ShortInt2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ShortInt2BooleanTable of() {
        return EMPTY;
    }

    public static ShortInt2BooleanTable copyOf(ShortInt2BooleanTable source) {
        if (source instanceof ImmutableShortInt2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortInt2BooleanHashTable copy = new ShortInt2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortInt2BooleanTable(copy);
    }

    public static ShortInt2BooleanTable wrap(ShortInt2BooleanTable target) {
        if (target instanceof ImmutableShortInt2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortInt2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(short row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(short row, int column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(short row, int column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short row, int column, ShortIntToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortInt2BooleanTableCursor cursor() {
        ShortInt2BooleanTableCursor cursor = delegate.cursor();
        return new ShortInt2BooleanTableCursor() {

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
