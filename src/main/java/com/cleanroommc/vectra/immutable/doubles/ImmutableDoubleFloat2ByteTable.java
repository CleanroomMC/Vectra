/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleFloatToByteFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2ByteTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleFloat2ByteHashTable;

public final class ImmutableDoubleFloat2ByteTable implements DoubleFloat2ByteTable, Immutable {

    private static final DoubleFloat2ByteTable EMPTY = new ImmutableDoubleFloat2ByteTable(new DoubleFloat2ByteHashTable());

    private final DoubleFloat2ByteTable delegate;

    private ImmutableDoubleFloat2ByteTable(DoubleFloat2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleFloat2ByteTable of() {
        return EMPTY;
    }

    public static DoubleFloat2ByteTable copyOf(DoubleFloat2ByteTable source) {
        if (source instanceof ImmutableDoubleFloat2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleFloat2ByteHashTable copy = new DoubleFloat2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleFloat2ByteTable(copy);
    }

    public static DoubleFloat2ByteTable wrap(DoubleFloat2ByteTable target) {
        if (target instanceof ImmutableDoubleFloat2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleFloat2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(double row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(double row, float column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(double row, float column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(double row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(double row, float column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(double row, float column, DoubleFloatToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleFloat2ByteTableCursor cursor() {
        DoubleFloat2ByteTableCursor cursor = delegate.cursor();
        return new DoubleFloat2ByteTableCursor() {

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
            public float column() {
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
