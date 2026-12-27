/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteShortToDoubleFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2DoubleTable;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteShort2DoubleHashTable;

public final class ImmutableByteShort2DoubleTable implements ByteShort2DoubleTable, Immutable {

    private static final ByteShort2DoubleTable EMPTY = new ImmutableByteShort2DoubleTable(new ByteShort2DoubleHashTable());

    private final ByteShort2DoubleTable delegate;

    private ImmutableByteShort2DoubleTable(ByteShort2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ByteShort2DoubleTable of() {
        return EMPTY;
    }

    public static ByteShort2DoubleTable copyOf(ByteShort2DoubleTable source) {
        if (source instanceof ImmutableByteShort2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteShort2DoubleHashTable copy = new ByteShort2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteShort2DoubleTable(copy);
    }

    public static ByteShort2DoubleTable wrap(ByteShort2DoubleTable target) {
        if (target instanceof ImmutableByteShort2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteShort2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(byte row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(byte row, short column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(byte row, short column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(byte row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(byte row, short column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(byte row, short column, ByteShortToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteShort2DoubleTableCursor cursor() {
        ByteShort2DoubleTableCursor cursor = delegate.cursor();
        return new ByteShort2DoubleTableCursor() {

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
            public short column() {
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
