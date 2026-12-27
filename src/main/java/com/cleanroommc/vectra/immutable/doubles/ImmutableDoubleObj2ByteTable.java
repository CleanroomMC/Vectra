/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjByteConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjToByteFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2ByteTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleObj2ByteHashTable;

public final class ImmutableDoubleObj2ByteTable<C> implements DoubleObj2ByteTable<C>, Immutable {

    private static final DoubleObj2ByteTable<?> EMPTY = new ImmutableDoubleObj2ByteTable<>(new DoubleObj2ByteHashTable<>());

    private final DoubleObj2ByteTable<C> delegate;

    private ImmutableDoubleObj2ByteTable(DoubleObj2ByteTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2ByteTable<C> of() {
        return (DoubleObj2ByteTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2ByteTable<C> copyOf(DoubleObj2ByteTable<C> source) {
        if (source instanceof ImmutableDoubleObj2ByteTable<?> immutable) {
            return (DoubleObj2ByteTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleObj2ByteHashTable<C> copy = new DoubleObj2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleObj2ByteTable<>(copy);
    }

    public static <C> DoubleObj2ByteTable<C> wrap(DoubleObj2ByteTable<C> target) {
        if (target instanceof ImmutableDoubleObj2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleObj2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(double row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(double row, C column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(double row, C column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(double row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(double row, C column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(double row, C column, DoubleObjToByteFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjByteConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleObj2ByteTableCursor<C> cursor() {
        DoubleObj2ByteTableCursor<C> cursor = delegate.cursor();
        return new DoubleObj2ByteTableCursor<>() {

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
            public C column() {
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
