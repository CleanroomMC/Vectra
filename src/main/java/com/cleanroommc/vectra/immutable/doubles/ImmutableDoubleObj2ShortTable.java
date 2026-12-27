/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjShortConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjToShortFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2ShortTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleObj2ShortHashTable;

public final class ImmutableDoubleObj2ShortTable<C> implements DoubleObj2ShortTable<C>, Immutable {

    private static final DoubleObj2ShortTable<?> EMPTY = new ImmutableDoubleObj2ShortTable<>(new DoubleObj2ShortHashTable<>());

    private final DoubleObj2ShortTable<C> delegate;

    private ImmutableDoubleObj2ShortTable(DoubleObj2ShortTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2ShortTable<C> of() {
        return (DoubleObj2ShortTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2ShortTable<C> copyOf(DoubleObj2ShortTable<C> source) {
        if (source instanceof ImmutableDoubleObj2ShortTable<?> immutable) {
            return (DoubleObj2ShortTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleObj2ShortHashTable<C> copy = new DoubleObj2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleObj2ShortTable<>(copy);
    }

    public static <C> DoubleObj2ShortTable<C> wrap(DoubleObj2ShortTable<C> target) {
        if (target instanceof ImmutableDoubleObj2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleObj2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(double row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(double row, C column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(double row, C column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(double row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(double row, C column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(double row, C column, DoubleObjToShortFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjShortConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleObj2ShortTableCursor<C> cursor() {
        DoubleObj2ShortTableCursor<C> cursor = delegate.cursor();
        return new DoubleObj2ShortTableCursor<>() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
