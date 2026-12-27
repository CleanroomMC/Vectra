/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleIntFunction;
import com.cleanroommc.vectra.api.function.DoubleIntObjConsumer;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2ObjTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleInt2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleInt2ObjHashTable;

public final class ImmutableDoubleInt2ObjTable<V> implements DoubleInt2ObjTable<V>, Immutable {

    private static final DoubleInt2ObjTable<?> EMPTY = new ImmutableDoubleInt2ObjTable<>(new DoubleInt2ObjHashTable<>());

    private final DoubleInt2ObjTable<V> delegate;

    private ImmutableDoubleInt2ObjTable(DoubleInt2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleInt2ObjTable<V> of() {
        return (DoubleInt2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleInt2ObjTable<V> copyOf(DoubleInt2ObjTable<V> source) {
        if (source instanceof ImmutableDoubleInt2ObjTable<?> immutable) {
            return (DoubleInt2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleInt2ObjHashTable<V> copy = new DoubleInt2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleInt2ObjTable<>(copy);
    }

    public static <V> DoubleInt2ObjTable<V> wrap(DoubleInt2ObjTable<V> target) {
        if (target instanceof ImmutableDoubleInt2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleInt2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(double row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(double row, int column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(double row, int column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(double row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(double row, int column, DoubleIntFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleIntObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleInt2ObjTableCursor<V> cursor() {
        DoubleInt2ObjTableCursor<V> cursor = delegate.cursor();
        return new DoubleInt2ObjTableCursor<>() {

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
            public int column() {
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
