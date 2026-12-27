/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteCharToDoubleFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2DoubleTable;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteChar2DoubleHashTable;

public final class ImmutableByteChar2DoubleTable implements ByteChar2DoubleTable, Immutable {

    private static final ByteChar2DoubleTable EMPTY = new ImmutableByteChar2DoubleTable(new ByteChar2DoubleHashTable());

    private final ByteChar2DoubleTable delegate;

    private ImmutableByteChar2DoubleTable(ByteChar2DoubleTable delegate) {
        this.delegate = delegate;
    }

    public static ByteChar2DoubleTable of() {
        return EMPTY;
    }

    public static ByteChar2DoubleTable copyOf(ByteChar2DoubleTable source) {
        if (source instanceof ImmutableByteChar2DoubleTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteChar2DoubleHashTable copy = new ByteChar2DoubleHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteChar2DoubleTable(copy);
    }

    public static ByteChar2DoubleTable wrap(ByteChar2DoubleTable target) {
        if (target instanceof ImmutableByteChar2DoubleTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteChar2DoubleTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(byte row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(byte row, char column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(byte row, char column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(byte row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(byte row, char column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(byte row, char column, ByteCharToDoubleFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharDoubleConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteChar2DoubleTableCursor cursor() {
        ByteChar2DoubleTableCursor cursor = delegate.cursor();
        return new ByteChar2DoubleTableCursor() {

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
            public char column() {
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
