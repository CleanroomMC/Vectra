/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjDoubleConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjToDoubleFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2DoubleTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleObj2DoubleHashTable;

public final class ImmutableDoubleObj2DoubleTable<C> implements DoubleObj2DoubleTable<C>, Immutable {

    private static final DoubleObj2DoubleTable<?> EMPTY = new ImmutableDoubleObj2DoubleTable<>(new DoubleObj2DoubleHashTable<>());

    private final DoubleObj2DoubleTable<C> delegate;

    private ImmutableDoubleObj2DoubleTable(DoubleObj2DoubleTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2DoubleTable<C> of() {
        return (DoubleObj2DoubleTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2DoubleTable<C> copyOf(DoubleObj2DoubleTable<C> source) {
        if (source instanceof ImmutableDoubleObj2DoubleTable<?> immutable) {
            return (DoubleObj2DoubleTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleObj2DoubleHashTable<C> copy = new DoubleObj2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleObj2DoubleTable<>(copy);
    }

    public static <C> DoubleObj2DoubleTable<C> wrap(DoubleObj2DoubleTable<C> target) {
        if (target instanceof ImmutableDoubleObj2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleObj2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(double row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(double row, C column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(double row, C column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(double row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(double row, C column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(double row, C column, DoubleObjToDoubleFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjDoubleConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleObj2DoubleTableCursor<C> cursor() {
        DoubleObj2DoubleTableCursor<C> cursor = delegate.cursor();
        return new DoubleObj2DoubleTableCursor<>() {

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
