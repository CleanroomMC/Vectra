/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleDoubleToByteFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2ByteTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2ByteHashTable;

public final class ImmutableDoubleDouble2ByteTable implements DoubleDouble2ByteTable, Immutable {

    private static final DoubleDouble2ByteTable EMPTY = new ImmutableDoubleDouble2ByteTable(new DoubleDouble2ByteHashTable());

    private final DoubleDouble2ByteTable delegate;

    private ImmutableDoubleDouble2ByteTable(DoubleDouble2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleDouble2ByteTable of() {
        return EMPTY;
    }

    public static DoubleDouble2ByteTable copyOf(DoubleDouble2ByteTable source) {
        if (source instanceof ImmutableDoubleDouble2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleDouble2ByteHashTable copy = new DoubleDouble2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleDouble2ByteTable(copy);
    }

    public static DoubleDouble2ByteTable wrap(DoubleDouble2ByteTable target) {
        if (target instanceof ImmutableDoubleDouble2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleDouble2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(double row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(double row, double column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(double row, double column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(double row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(double row, double column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(double row, double column, DoubleDoubleToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleDouble2ByteTableCursor cursor() {
        DoubleDouble2ByteTableCursor cursor = delegate.cursor();
        return new DoubleDouble2ByteTableCursor() {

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
            public double column() {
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
