/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleByteByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleByteToByteFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2ByteTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleByte2ByteHashTable;

public final class ImmutableDoubleByte2ByteTable implements DoubleByte2ByteTable, Immutable {

    private static final DoubleByte2ByteTable EMPTY = new ImmutableDoubleByte2ByteTable(new DoubleByte2ByteHashTable());

    private final DoubleByte2ByteTable delegate;

    private ImmutableDoubleByte2ByteTable(DoubleByte2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleByte2ByteTable of() {
        return EMPTY;
    }

    public static DoubleByte2ByteTable copyOf(DoubleByte2ByteTable source) {
        if (source instanceof ImmutableDoubleByte2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleByte2ByteHashTable copy = new DoubleByte2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleByte2ByteTable(copy);
    }

    public static DoubleByte2ByteTable wrap(DoubleByte2ByteTable target) {
        if (target instanceof ImmutableDoubleByte2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleByte2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(double row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(double row, byte column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(double row, byte column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(double row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(double row, byte column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(double row, byte column, DoubleByteToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleByte2ByteTableCursor cursor() {
        DoubleByte2ByteTableCursor cursor = delegate.cursor();
        return new DoubleByte2ByteTableCursor() {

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
