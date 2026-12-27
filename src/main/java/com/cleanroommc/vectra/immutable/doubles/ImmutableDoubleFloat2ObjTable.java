/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleFloatFunction;
import com.cleanroommc.vectra.api.function.DoubleFloatObjConsumer;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2ObjTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleFloat2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleFloat2ObjHashTable;

public final class ImmutableDoubleFloat2ObjTable<V> implements DoubleFloat2ObjTable<V>, Immutable {

    private static final DoubleFloat2ObjTable<?> EMPTY = new ImmutableDoubleFloat2ObjTable<>(new DoubleFloat2ObjHashTable<>());

    private final DoubleFloat2ObjTable<V> delegate;

    private ImmutableDoubleFloat2ObjTable(DoubleFloat2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleFloat2ObjTable<V> of() {
        return (DoubleFloat2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleFloat2ObjTable<V> copyOf(DoubleFloat2ObjTable<V> source) {
        if (source instanceof ImmutableDoubleFloat2ObjTable<?> immutable) {
            return (DoubleFloat2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleFloat2ObjHashTable<V> copy = new DoubleFloat2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleFloat2ObjTable<>(copy);
    }

    public static <V> DoubleFloat2ObjTable<V> wrap(DoubleFloat2ObjTable<V> target) {
        if (target instanceof ImmutableDoubleFloat2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleFloat2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(double row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(double row, float column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(double row, float column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(double row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(double row, float column, DoubleFloatFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleFloatObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleFloat2ObjTableCursor<V> cursor() {
        DoubleFloat2ObjTableCursor<V> cursor = delegate.cursor();
        return new DoubleFloat2ObjTableCursor<>() {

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
            public float column() {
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
