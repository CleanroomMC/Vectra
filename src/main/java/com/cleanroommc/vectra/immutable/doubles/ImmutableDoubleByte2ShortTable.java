/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleByteShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleByteToShortFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2ShortTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleByte2ShortHashTable;

public final class ImmutableDoubleByte2ShortTable implements DoubleByte2ShortTable, Immutable {

    private static final DoubleByte2ShortTable EMPTY = new ImmutableDoubleByte2ShortTable(new DoubleByte2ShortHashTable());

    private final DoubleByte2ShortTable delegate;

    private ImmutableDoubleByte2ShortTable(DoubleByte2ShortTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleByte2ShortTable of() {
        return EMPTY;
    }

    public static DoubleByte2ShortTable copyOf(DoubleByte2ShortTable source) {
        if (source instanceof ImmutableDoubleByte2ShortTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleByte2ShortHashTable copy = new DoubleByte2ShortHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleByte2ShortTable(copy);
    }

    public static DoubleByte2ShortTable wrap(DoubleByte2ShortTable target) {
        if (target instanceof ImmutableDoubleByte2ShortTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleByte2ShortTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(double row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(double row, byte column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(double row, byte column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(double row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(double row, byte column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(double row, byte column, DoubleByteToShortFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteShortConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleByte2ShortTableCursor cursor() {
        DoubleByte2ShortTableCursor cursor = delegate.cursor();
        return new DoubleByte2ShortTableCursor() {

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
