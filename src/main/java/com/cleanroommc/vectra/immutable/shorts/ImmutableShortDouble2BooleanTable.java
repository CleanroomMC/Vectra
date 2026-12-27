/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortDoubleToBooleanFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2BooleanTable;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortDouble2BooleanHashTable;

public final class ImmutableShortDouble2BooleanTable implements ShortDouble2BooleanTable, Immutable {

    private static final ShortDouble2BooleanTable EMPTY = new ImmutableShortDouble2BooleanTable(new ShortDouble2BooleanHashTable());

    private final ShortDouble2BooleanTable delegate;

    private ImmutableShortDouble2BooleanTable(ShortDouble2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ShortDouble2BooleanTable of() {
        return EMPTY;
    }

    public static ShortDouble2BooleanTable copyOf(ShortDouble2BooleanTable source) {
        if (source instanceof ImmutableShortDouble2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortDouble2BooleanHashTable copy = new ShortDouble2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortDouble2BooleanTable(copy);
    }

    public static ShortDouble2BooleanTable wrap(ShortDouble2BooleanTable target) {
        if (target instanceof ImmutableShortDouble2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortDouble2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(short row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(short row, double column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(short row, double column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short row, double column, ShortDoubleToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortDouble2BooleanTableCursor cursor() {
        ShortDouble2BooleanTableCursor cursor = delegate.cursor();
        return new ShortDouble2BooleanTableCursor() {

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
