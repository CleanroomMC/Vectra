/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleShortByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleShortToByteFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2ByteTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleShort2ByteHashTable;

public final class ImmutableDoubleShort2ByteTable implements DoubleShort2ByteTable, Immutable {

    private static final DoubleShort2ByteTable EMPTY = new ImmutableDoubleShort2ByteTable(new DoubleShort2ByteHashTable());

    private final DoubleShort2ByteTable delegate;

    private ImmutableDoubleShort2ByteTable(DoubleShort2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleShort2ByteTable of() {
        return EMPTY;
    }

    public static DoubleShort2ByteTable copyOf(DoubleShort2ByteTable source) {
        if (source instanceof ImmutableDoubleShort2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleShort2ByteHashTable copy = new DoubleShort2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleShort2ByteTable(copy);
    }

    public static DoubleShort2ByteTable wrap(DoubleShort2ByteTable target) {
        if (target instanceof ImmutableDoubleShort2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleShort2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(double row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(double row, short column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(double row, short column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(double row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(double row, short column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(double row, short column, DoubleShortToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleShort2ByteTableCursor cursor() {
        DoubleShort2ByteTableCursor cursor = delegate.cursor();
        return new DoubleShort2ByteTableCursor() {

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
            public short column() {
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
