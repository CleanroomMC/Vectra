/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatToDoubleFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2DoubleTable;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteFloat2DoubleHashTable;

public final class ImmutableByteFloat2DoubleTable implements ByteFloat2DoubleTable, Immutable {

    private static final ByteFloat2DoubleTable EMPTY = new ImmutableByteFloat2DoubleTable(new ByteFloat2DoubleHashTable());

    private final ByteFloat2DoubleTable delegate;

    private ImmutableByteFloat2DoubleTable(ByteFloat2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ByteFloat2DoubleTable of() {
        return EMPTY;
    }

    public static ByteFloat2DoubleTable copyOf(ByteFloat2DoubleTable source) {
        if (source instanceof ImmutableByteFloat2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteFloat2DoubleHashTable copy = new ByteFloat2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteFloat2DoubleTable(copy);
    }

    public static ByteFloat2DoubleTable wrap(ByteFloat2DoubleTable target) {
        if (target instanceof ImmutableByteFloat2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteFloat2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(byte row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(byte row, float column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(byte row, float column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(byte row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(byte row, float column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(byte row, float column, ByteFloatToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteFloat2DoubleTableCursor cursor() {
        ByteFloat2DoubleTableCursor cursor = delegate.cursor();
        return new ByteFloat2DoubleTableCursor() {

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
            public float column() {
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
