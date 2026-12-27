/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortObjDoubleConsumer;
import com.cleanroommc.vectra.api.function.ShortObjToDoubleFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2DoubleTable;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortObj2DoubleHashTable;

public final class ImmutableShortObj2DoubleTable<C> implements ShortObj2DoubleTable<C>, Immutable {

    private static final ShortObj2DoubleTable<?> EMPTY = new ImmutableShortObj2DoubleTable<>(new ShortObj2DoubleHashTable<>());

    private final ShortObj2DoubleTable<C> delegate;

    private ImmutableShortObj2DoubleTable(ShortObj2DoubleTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2DoubleTable<C> of() {
        return (ShortObj2DoubleTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2DoubleTable<C> copyOf(ShortObj2DoubleTable<C> source) {
        if (source instanceof ImmutableShortObj2DoubleTable<?> immutable) {
            return (ShortObj2DoubleTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortObj2DoubleHashTable<C> copy = new ShortObj2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortObj2DoubleTable<>(copy);
    }

    public static <C> ShortObj2DoubleTable<C> wrap(ShortObj2DoubleTable<C> target) {
        if (target instanceof ImmutableShortObj2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortObj2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(short row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(short row, C column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(short row, C column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(short row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(short row, C column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(short row, C column, ShortObjToDoubleFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjDoubleConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortObj2DoubleTableCursor<C> cursor() {
        ShortObj2DoubleTableCursor<C> cursor = delegate.cursor();
        return new ShortObj2DoubleTableCursor<>() {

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
            public short row() {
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
