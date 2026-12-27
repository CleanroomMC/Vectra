/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleByteLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleByteToLongFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2LongTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleByte2LongHashTable;

public final class ImmutableDoubleByte2LongTable implements DoubleByte2LongTable, Immutable {

    private static final DoubleByte2LongTable EMPTY = new ImmutableDoubleByte2LongTable(new DoubleByte2LongHashTable());

    private final DoubleByte2LongTable delegate;

    private ImmutableDoubleByte2LongTable(DoubleByte2LongTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleByte2LongTable of() {
        return EMPTY;
    }

    public static DoubleByte2LongTable copyOf(DoubleByte2LongTable source) {
        if (source instanceof ImmutableDoubleByte2LongTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleByte2LongHashTable copy = new DoubleByte2LongHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleByte2LongTable(copy);
    }

    public static DoubleByte2LongTable wrap(DoubleByte2LongTable target) {
        if (target instanceof ImmutableDoubleByte2LongTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleByte2LongTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(double row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(double row, byte column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(double row, byte column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(double row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(double row, byte column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(double row, byte column, DoubleByteToLongFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteLongConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleByte2LongTableCursor cursor() {
        DoubleByte2LongTableCursor cursor = delegate.cursor();
        return new DoubleByte2LongTableCursor() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
