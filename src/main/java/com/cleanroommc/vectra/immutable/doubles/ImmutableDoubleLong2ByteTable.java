/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleLongToByteFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2ByteTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleLong2ByteHashTable;

public final class ImmutableDoubleLong2ByteTable implements DoubleLong2ByteTable, Immutable {

    private static final DoubleLong2ByteTable EMPTY = new ImmutableDoubleLong2ByteTable(new DoubleLong2ByteHashTable());

    private final DoubleLong2ByteTable delegate;

    private ImmutableDoubleLong2ByteTable(DoubleLong2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static DoubleLong2ByteTable of() {
        return EMPTY;
    }

    public static DoubleLong2ByteTable copyOf(DoubleLong2ByteTable source) {
        if (source instanceof ImmutableDoubleLong2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleLong2ByteHashTable copy = new DoubleLong2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleLong2ByteTable(copy);
    }

    public static DoubleLong2ByteTable wrap(DoubleLong2ByteTable target) {
        if (target instanceof ImmutableDoubleLong2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleLong2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(double row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(double row, long column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(double row, long column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(double row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(double row, long column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(double row, long column, DoubleLongToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleLong2ByteTableCursor cursor() {
        DoubleLong2ByteTableCursor cursor = delegate.cursor();
        return new DoubleLong2ByteTableCursor() {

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
            public long column() {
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
