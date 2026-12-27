/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortByteToBooleanFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2BooleanTable;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortByte2BooleanHashTable;

public final class ImmutableShortByte2BooleanTable implements ShortByte2BooleanTable, Immutable {

    private static final ShortByte2BooleanTable EMPTY = new ImmutableShortByte2BooleanTable(new ShortByte2BooleanHashTable());

    private final ShortByte2BooleanTable delegate;

    private ImmutableShortByte2BooleanTable(ShortByte2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static ShortByte2BooleanTable of() {
        return EMPTY;
    }

    public static ShortByte2BooleanTable copyOf(ShortByte2BooleanTable source) {
        if (source instanceof ImmutableShortByte2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortByte2BooleanHashTable copy = new ShortByte2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortByte2BooleanTable(copy);
    }

    public static ShortByte2BooleanTable wrap(ShortByte2BooleanTable target) {
        if (target instanceof ImmutableShortByte2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortByte2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(short row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(short row, byte column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(short row, byte column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short row, byte column, ShortByteToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortByte2BooleanTableCursor cursor() {
        ShortByte2BooleanTableCursor cursor = delegate.cursor();
        return new ShortByte2BooleanTableCursor() {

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
            public byte column() {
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
