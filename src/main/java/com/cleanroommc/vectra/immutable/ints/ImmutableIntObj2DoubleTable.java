/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjDoubleConsumer;
import com.cleanroommc.vectra.api.function.IntObjToDoubleFunction;
import com.cleanroommc.vectra.api.table.ints.IntObj2DoubleTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntObj2DoubleHashTable;

public final class ImmutableIntObj2DoubleTable<C> implements IntObj2DoubleTable<C>, Immutable {

    private static final IntObj2DoubleTable<?> EMPTY = new ImmutableIntObj2DoubleTable<>(new IntObj2DoubleHashTable<>());

    private final IntObj2DoubleTable<C> delegate;

    private ImmutableIntObj2DoubleTable(IntObj2DoubleTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2DoubleTable<C> of() {
        return (IntObj2DoubleTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2DoubleTable<C> copyOf(IntObj2DoubleTable<C> source) {
        if (source instanceof ImmutableIntObj2DoubleTable<?> immutable) {
            return (IntObj2DoubleTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntObj2DoubleHashTable<C> copy = new IntObj2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntObj2DoubleTable<>(copy);
    }

    public static <C> IntObj2DoubleTable<C> wrap(IntObj2DoubleTable<C> target) {
        if (target instanceof ImmutableIntObj2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntObj2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(int row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(int row, C column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(int row, C column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(int row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(int row, C column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(int row, C column, IntObjToDoubleFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjDoubleConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public IntObj2DoubleTableCursor<C> cursor() {
        IntObj2DoubleTableCursor<C> cursor = delegate.cursor();
        return new IntObj2DoubleTableCursor<>() {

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
            public int row() {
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
