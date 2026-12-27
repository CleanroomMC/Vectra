/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteObjDoubleConsumer;
import com.cleanroommc.vectra.api.function.ByteObjToDoubleFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2DoubleTable;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteObj2DoubleHashTable;

public final class ImmutableByteObj2DoubleTable<C> implements ByteObj2DoubleTable<C>, Immutable {

    private static final ByteObj2DoubleTable<?> EMPTY = new ImmutableByteObj2DoubleTable<>(new ByteObj2DoubleHashTable<>());

    private final ByteObj2DoubleTable<C> delegate;

    private ImmutableByteObj2DoubleTable(ByteObj2DoubleTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2DoubleTable<C> of() {
        return (ByteObj2DoubleTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2DoubleTable<C> copyOf(ByteObj2DoubleTable<C> source) {
        if (source instanceof ImmutableByteObj2DoubleTable<?> immutable) {
            return (ByteObj2DoubleTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteObj2DoubleHashTable<C> copy = new ByteObj2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteObj2DoubleTable<>(copy);
    }

    public static <C> ByteObj2DoubleTable<C> wrap(ByteObj2DoubleTable<C> target) {
        if (target instanceof ImmutableByteObj2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteObj2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(byte row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(byte row, C column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(byte row, C column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(byte row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(byte row, C column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(byte row, C column, ByteObjToDoubleFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjDoubleConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteObj2DoubleTableCursor<C> cursor() {
        ByteObj2DoubleTableCursor<C> cursor = delegate.cursor();
        return new ByteObj2DoubleTableCursor<>() {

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
            public C column() {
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
