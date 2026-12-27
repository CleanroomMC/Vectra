/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongObjDoubleConsumer;
import com.cleanroommc.vectra.api.function.LongObjToDoubleFunction;
import com.cleanroommc.vectra.api.table.longs.LongObj2DoubleTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongObj2DoubleHashTable;

public final class ImmutableLongObj2DoubleTable<C> implements LongObj2DoubleTable<C>, Immutable {

    private static final LongObj2DoubleTable<?> EMPTY = new ImmutableLongObj2DoubleTable<>(new LongObj2DoubleHashTable<>());

    private final LongObj2DoubleTable<C> delegate;

    private ImmutableLongObj2DoubleTable(LongObj2DoubleTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2DoubleTable<C> of() {
        return (LongObj2DoubleTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2DoubleTable<C> copyOf(LongObj2DoubleTable<C> source) {
        if (source instanceof ImmutableLongObj2DoubleTable<?> immutable) {
            return (LongObj2DoubleTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongObj2DoubleHashTable<C> copy = new LongObj2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongObj2DoubleTable<>(copy);
    }

    public static <C> LongObj2DoubleTable<C> wrap(LongObj2DoubleTable<C> target) {
        if (target instanceof ImmutableLongObj2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongObj2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(long row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(long row, C column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(long row, C column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(long row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(long row, C column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(long row, C column, LongObjToDoubleFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjDoubleConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public LongObj2DoubleTableCursor<C> cursor() {
        LongObj2DoubleTableCursor<C> cursor = delegate.cursor();
        return new LongObj2DoubleTableCursor<>() {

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
            public long row() {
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
