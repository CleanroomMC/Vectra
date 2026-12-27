/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortCharBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortCharToBooleanFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2BooleanTable;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortChar2BooleanHashTable;

public final class ImmutableShortChar2BooleanTable implements ShortChar2BooleanTable, Immutable {

    private static final ShortChar2BooleanTable EMPTY = new ImmutableShortChar2BooleanTable(new ShortChar2BooleanHashTable());

    private final ShortChar2BooleanTable delegate;

    private ImmutableShortChar2BooleanTable(ShortChar2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ShortChar2BooleanTable of() {
        return EMPTY;
    }

    public static ShortChar2BooleanTable copyOf(ShortChar2BooleanTable source) {
        if (source instanceof ImmutableShortChar2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortChar2BooleanHashTable copy = new ShortChar2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortChar2BooleanTable(copy);
    }

    public static ShortChar2BooleanTable wrap(ShortChar2BooleanTable target) {
        if (target instanceof ImmutableShortChar2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortChar2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(short row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(short row, char column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(short row, char column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short row, char column, ShortCharToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortChar2BooleanTableCursor cursor() {
        ShortChar2BooleanTableCursor cursor = delegate.cursor();
        return new ShortChar2BooleanTableCursor() {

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
