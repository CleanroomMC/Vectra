/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.LongByteToDoubleFunction;
import com.cleanroommc.vectra.api.table.longs.LongByte2DoubleTable;
import com.cleanroommc.vectra.api.table.longs.LongByte2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongByte2DoubleHashTable;

public final class ImmutableLongByte2DoubleTable implements LongByte2DoubleTable, Immutable {

    private static final LongByte2DoubleTable EMPTY = new ImmutableLongByte2DoubleTable(new LongByte2DoubleHashTable());

    private final LongByte2DoubleTable delegate;

    private ImmutableLongByte2DoubleTable(LongByte2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static LongByte2DoubleTable of() {
        return EMPTY;
    }

    public static LongByte2DoubleTable copyOf(LongByte2DoubleTable source) {
        if (source instanceof ImmutableLongByte2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongByte2DoubleHashTable copy = new LongByte2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongByte2DoubleTable(copy);
    }

    public static LongByte2DoubleTable wrap(LongByte2DoubleTable target) {
        if (target instanceof ImmutableLongByte2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongByte2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(long row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(long row, byte column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(long row, byte column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(long row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(long row, byte column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(long row, byte column, LongByteToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongByte2DoubleTableCursor cursor() {
        LongByte2DoubleTableCursor cursor = delegate.cursor();
        return new LongByte2DoubleTableCursor() {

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
            public long row() {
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
