/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleCharByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleCharToByteFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2ByteTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleChar2ByteHashTable;

public final class ImmutableDoubleChar2ByteTable implements DoubleChar2ByteTable, Immutable {

    private static final DoubleChar2ByteTable EMPTY = new ImmutableDoubleChar2ByteTable(new DoubleChar2ByteHashTable());

    private final DoubleChar2ByteTable delegate;

    private ImmutableDoubleChar2ByteTable(DoubleChar2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleChar2ByteTable of() {
        return EMPTY;
    }

    public static DoubleChar2ByteTable copyOf(DoubleChar2ByteTable source) {
        if (source instanceof ImmutableDoubleChar2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleChar2ByteHashTable copy = new DoubleChar2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleChar2ByteTable(copy);
    }

    public static DoubleChar2ByteTable wrap(DoubleChar2ByteTable target) {
        if (target instanceof ImmutableDoubleChar2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleChar2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(double row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(double row, char column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(double row, char column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(double row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(double row, char column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(double row, char column, DoubleCharToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleChar2ByteTableCursor cursor() {
        DoubleChar2ByteTableCursor cursor = delegate.cursor();
        return new DoubleChar2ByteTableCursor() {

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
            public char column() {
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
