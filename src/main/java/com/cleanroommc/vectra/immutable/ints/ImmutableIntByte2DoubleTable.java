/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntByteToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntByte2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntByte2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntByte2DoubleHashTable;

public final class ImmutableIntByte2DoubleTable implements IntByte2DoubleTable, Immutable {

    private static final IntByte2DoubleTable EMPTY = new ImmutableIntByte2DoubleTable(new IntByte2DoubleHashTable());

    private final IntByte2DoubleTable delegate;

    private ImmutableIntByte2DoubleTable(IntByte2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static IntByte2DoubleTable of() {
        return EMPTY;
    }

    public static IntByte2DoubleTable copyOf(IntByte2DoubleTable source) {
        if (source instanceof ImmutableIntByte2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntByte2DoubleHashTable copy = new IntByte2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntByte2DoubleTable(copy);
    }

    public static IntByte2DoubleTable wrap(IntByte2DoubleTable target) {
        if (target instanceof ImmutableIntByte2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntByte2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(int row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(int row, byte column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(int row, byte column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(int row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(int row, byte column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(int row, byte column, IntByteToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntByte2DoubleTableCursor cursor() {
        IntByte2DoubleTableCursor cursor = delegate.cursor();
        return new IntByte2DoubleTableCursor() {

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
            public int row() {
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
