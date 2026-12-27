/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleByteToDoubleFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2DoubleTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleByte2DoubleHashTable;

public final class ImmutableDoubleByte2DoubleTable implements DoubleByte2DoubleTable, Immutable {

    private static final DoubleByte2DoubleTable EMPTY = new ImmutableDoubleByte2DoubleTable(new DoubleByte2DoubleHashTable());

    private final DoubleByte2DoubleTable delegate;

    private ImmutableDoubleByte2DoubleTable(DoubleByte2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleByte2DoubleTable of() {
        return EMPTY;
    }

    public static DoubleByte2DoubleTable copyOf(DoubleByte2DoubleTable source) {
        if (source instanceof ImmutableDoubleByte2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleByte2DoubleHashTable copy = new DoubleByte2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleByte2DoubleTable(copy);
    }

    public static DoubleByte2DoubleTable wrap(DoubleByte2DoubleTable target) {
        if (target instanceof ImmutableDoubleByte2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleByte2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(double row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(double row, byte column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(double row, byte column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double row, byte column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double row, byte column, DoubleByteToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleByte2DoubleTableCursor cursor() {
        DoubleByte2DoubleTableCursor cursor = delegate.cursor();
        return new DoubleByte2DoubleTableCursor() {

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
            public double row() {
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
