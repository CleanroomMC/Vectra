/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortByteToDoubleFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2DoubleTable;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortByte2DoubleHashTable;

public final class ImmutableShortByte2DoubleTable implements ShortByte2DoubleTable, Immutable {

    private static final ShortByte2DoubleTable EMPTY = new ImmutableShortByte2DoubleTable(new ShortByte2DoubleHashTable());

    private final ShortByte2DoubleTable delegate;

    private ImmutableShortByte2DoubleTable(ShortByte2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ShortByte2DoubleTable of() {
        return EMPTY;
    }

    public static ShortByte2DoubleTable copyOf(ShortByte2DoubleTable source) {
        if (source instanceof ImmutableShortByte2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortByte2DoubleHashTable copy = new ShortByte2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableShortByte2DoubleTable(copy);
    }

    public static ShortByte2DoubleTable wrap(ShortByte2DoubleTable target) {
        if (target instanceof ImmutableShortByte2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortByte2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(short row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(short row, byte column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(short row, byte column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(short row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(short row, byte column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(short row, byte column, ShortByteToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ShortByte2DoubleTableCursor cursor() {
        ShortByte2DoubleTableCursor cursor = delegate.cursor();
        return new ShortByte2DoubleTableCursor() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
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
