/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleIntToByteFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2ByteTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleInt2ByteHashTable;

public final class ImmutableDoubleInt2ByteTable implements DoubleInt2ByteTable, Immutable {

    private static final DoubleInt2ByteTable EMPTY = new ImmutableDoubleInt2ByteTable(new DoubleInt2ByteHashTable());

    private final DoubleInt2ByteTable delegate;

    private ImmutableDoubleInt2ByteTable(DoubleInt2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleInt2ByteTable of() {
        return EMPTY;
    }

    public static DoubleInt2ByteTable copyOf(DoubleInt2ByteTable source) {
        if (source instanceof ImmutableDoubleInt2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleInt2ByteHashTable copy = new DoubleInt2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleInt2ByteTable(copy);
    }

    public static DoubleInt2ByteTable wrap(DoubleInt2ByteTable target) {
        if (target instanceof ImmutableDoubleInt2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleInt2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(double row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(double row, int column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(double row, int column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(double row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(double row, int column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(double row, int column, DoubleIntToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleInt2ByteTableCursor cursor() {
        DoubleInt2ByteTableCursor cursor = delegate.cursor();
        return new DoubleInt2ByteTableCursor() {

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
            public int column() {
                return cursor.column();
            }

            @Override
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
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
