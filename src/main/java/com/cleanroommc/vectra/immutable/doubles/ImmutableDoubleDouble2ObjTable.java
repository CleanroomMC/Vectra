/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleDoubleFunction;
import com.cleanroommc.vectra.api.function.DoubleDoubleObjConsumer;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2ObjTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleDouble2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleDouble2ObjHashTable;

public final class ImmutableDoubleDouble2ObjTable<V> implements DoubleDouble2ObjTable<V>, Immutable {

    private static final DoubleDouble2ObjTable<?> EMPTY = new ImmutableDoubleDouble2ObjTable<>(new DoubleDouble2ObjHashTable<>());

    private final DoubleDouble2ObjTable<V> delegate;

    private ImmutableDoubleDouble2ObjTable(DoubleDouble2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleDouble2ObjTable<V> of() {
        return (DoubleDouble2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleDouble2ObjTable<V> copyOf(DoubleDouble2ObjTable<V> source) {
        if (source instanceof ImmutableDoubleDouble2ObjTable<?> immutable) {
            return (DoubleDouble2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleDouble2ObjHashTable<V> copy = new DoubleDouble2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleDouble2ObjTable<>(copy);
    }

    public static <V> DoubleDouble2ObjTable<V> wrap(DoubleDouble2ObjTable<V> target) {
        if (target instanceof ImmutableDoubleDouble2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleDouble2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(double row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(double row, double column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(double row, double column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(double row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(double row, double column, DoubleDoubleFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleDoubleObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleDouble2ObjTableCursor<V> cursor() {
        DoubleDouble2ObjTableCursor<V> cursor = delegate.cursor();
        return new DoubleDouble2ObjTableCursor<>() {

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
            public double column() {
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
