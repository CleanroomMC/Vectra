/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjLongConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjToLongFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2LongTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleObj2LongHashTable;

public final class ImmutableDoubleObj2LongTable<C> implements DoubleObj2LongTable<C>, Immutable {

    private static final DoubleObj2LongTable<?> EMPTY = new ImmutableDoubleObj2LongTable<>(new DoubleObj2LongHashTable<>());

    private final DoubleObj2LongTable<C> delegate;

    private ImmutableDoubleObj2LongTable(DoubleObj2LongTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2LongTable<C> of() {
        return (DoubleObj2LongTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2LongTable<C> copyOf(DoubleObj2LongTable<C> source) {
        if (source instanceof ImmutableDoubleObj2LongTable<?> immutable) {
            return (DoubleObj2LongTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleObj2LongHashTable<C> copy = new DoubleObj2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleObj2LongTable<>(copy);
    }

    public static <C> DoubleObj2LongTable<C> wrap(DoubleObj2LongTable<C> target) {
        if (target instanceof ImmutableDoubleObj2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleObj2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(double row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(double row, C column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(double row, C column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(double row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(double row, C column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(double row, C column, DoubleObjToLongFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjLongConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleObj2LongTableCursor<C> cursor() {
        DoubleObj2LongTableCursor<C> cursor = delegate.cursor();
        return new DoubleObj2LongTableCursor<>() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
