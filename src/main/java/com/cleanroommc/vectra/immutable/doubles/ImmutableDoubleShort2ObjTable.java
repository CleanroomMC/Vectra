/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleShortFunction;
import com.cleanroommc.vectra.api.function.DoubleShortObjConsumer;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2ObjTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleShort2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleShort2ObjHashTable;

public final class ImmutableDoubleShort2ObjTable<V> implements DoubleShort2ObjTable<V>, Immutable {

    private static final DoubleShort2ObjTable<?> EMPTY = new ImmutableDoubleShort2ObjTable<>(new DoubleShort2ObjHashTable<>());

    private final DoubleShort2ObjTable<V> delegate;

    private ImmutableDoubleShort2ObjTable(DoubleShort2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleShort2ObjTable<V> of() {
        return (DoubleShort2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleShort2ObjTable<V> copyOf(DoubleShort2ObjTable<V> source) {
        if (source instanceof ImmutableDoubleShort2ObjTable<?> immutable) {
            return (DoubleShort2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleShort2ObjHashTable<V> copy = new DoubleShort2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleShort2ObjTable<>(copy);
    }

    public static <V> DoubleShort2ObjTable<V> wrap(DoubleShort2ObjTable<V> target) {
        if (target instanceof ImmutableDoubleShort2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleShort2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(double row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(double row, short column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(double row, short column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(double row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(double row, short column, DoubleShortFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleShortObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleShort2ObjTableCursor<V> cursor() {
        DoubleShort2ObjTableCursor<V> cursor = delegate.cursor();
        return new DoubleShort2ObjTableCursor<>() {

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
            public short column() {
                return cursor.column();
            }

            @Override
            public V value() {
                return cursor.value();
            }

            @Override
            public void value(V value) {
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
