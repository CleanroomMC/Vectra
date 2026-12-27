/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortFloatToBooleanFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2BooleanTable;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortFloat2BooleanHashTable;

public final class ImmutableShortFloat2BooleanTable implements ShortFloat2BooleanTable, Immutable {

    private static final ShortFloat2BooleanTable EMPTY = new ImmutableShortFloat2BooleanTable(new ShortFloat2BooleanHashTable());

    private final ShortFloat2BooleanTable delegate;

    private ImmutableShortFloat2BooleanTable(ShortFloat2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ShortFloat2BooleanTable of() {
        return EMPTY;
    }

    public static ShortFloat2BooleanTable copyOf(ShortFloat2BooleanTable source) {
        if (source instanceof ImmutableShortFloat2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortFloat2BooleanHashTable copy = new ShortFloat2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortFloat2BooleanTable(copy);
    }

    public static ShortFloat2BooleanTable wrap(ShortFloat2BooleanTable target) {
        if (target instanceof ImmutableShortFloat2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortFloat2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(short row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(short row, float column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(short row, float column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short row, float column, ShortFloatToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortFloat2BooleanTableCursor cursor() {
        ShortFloat2BooleanTableCursor cursor = delegate.cursor();
        return new ShortFloat2BooleanTableCursor() {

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
