/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2DoubleTable;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteInt2DoubleHashTable;

public final class ImmutableByteInt2DoubleTable implements ByteInt2DoubleTable, Immutable {

    private static final ByteInt2DoubleTable EMPTY = new ImmutableByteInt2DoubleTable(new ByteInt2DoubleHashTable());

    private final ByteInt2DoubleTable delegate;

    private ImmutableByteInt2DoubleTable(ByteInt2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ByteInt2DoubleTable of() {
        return EMPTY;
    }

    public static ByteInt2DoubleTable copyOf(ByteInt2DoubleTable source) {
        if (source instanceof ImmutableByteInt2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteInt2DoubleHashTable copy = new ByteInt2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteInt2DoubleTable(copy);
    }

    public static ByteInt2DoubleTable wrap(ByteInt2DoubleTable target) {
        if (target instanceof ImmutableByteInt2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteInt2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(byte row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(byte row, int column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(byte row, int column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(byte row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(byte row, int column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(byte row, int column, ByteIntToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteInt2DoubleTableCursor cursor() {
        ByteInt2DoubleTableCursor cursor = delegate.cursor();
        return new ByteInt2DoubleTableCursor() {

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
            public int column() {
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
