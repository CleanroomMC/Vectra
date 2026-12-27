/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortByteShortConsumer;
import com.cleanroommc.vectra.api.function.ShortByteToShortFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2ShortTable;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortByte2ShortHashTable;

public final class ImmutableShortByte2ShortTable implements ShortByte2ShortTable, Immutable {

    private static final ShortByte2ShortTable EMPTY = new ImmutableShortByte2ShortTable(new ShortByte2ShortHashTable());

    private final ShortByte2ShortTable delegate;

    private ImmutableShortByte2ShortTable(ShortByte2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static ShortByte2ShortTable of() {
        return EMPTY;
    }

    public static ShortByte2ShortTable copyOf(ShortByte2ShortTable source) {
        if (source instanceof ImmutableShortByte2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortByte2ShortHashTable copy = new ShortByte2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortByte2ShortTable(copy);
    }

    public static ShortByte2ShortTable wrap(ShortByte2ShortTable target) {
        if (target instanceof ImmutableShortByte2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortByte2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(short row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(short row, byte column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(short row, byte column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short row, byte column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short row, byte column, ShortByteToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortByte2ShortTableCursor cursor() {
        ShortByte2ShortTableCursor cursor = delegate.cursor();
        return new ShortByte2ShortTableCursor() {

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
