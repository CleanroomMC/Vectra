/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteByteToDoubleFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2DoubleTable;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteByte2DoubleHashTable;

public final class ImmutableByteByte2DoubleTable implements ByteByte2DoubleTable, Immutable {

    private static final ByteByte2DoubleTable EMPTY = new ImmutableByteByte2DoubleTable(new ByteByte2DoubleHashTable());

    private final ByteByte2DoubleTable delegate;

    private ImmutableByteByte2DoubleTable(ByteByte2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ByteByte2DoubleTable of() {
        return EMPTY;
    }

    public static ByteByte2DoubleTable copyOf(ByteByte2DoubleTable source) {
        if (source instanceof ImmutableByteByte2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteByte2DoubleHashTable copy = new ByteByte2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteByte2DoubleTable(copy);
    }

    public static ByteByte2DoubleTable wrap(ByteByte2DoubleTable target) {
        if (target instanceof ImmutableByteByte2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteByte2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(byte row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(byte row, byte column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(byte row, byte column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(byte row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(byte row, byte column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(byte row, byte column, ByteByteToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteByte2DoubleTableCursor cursor() {
        ByteByte2DoubleTableCursor cursor = delegate.cursor();
        return new ByteByte2DoubleTableCursor() {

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
            public byte row() {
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
