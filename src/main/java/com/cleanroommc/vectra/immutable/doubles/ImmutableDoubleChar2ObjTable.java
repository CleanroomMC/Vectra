/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleCharFunction;
import com.cleanroommc.vectra.api.function.DoubleCharObjConsumer;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2ObjTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleChar2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleChar2ObjHashTable;

public final class ImmutableDoubleChar2ObjTable<V> implements DoubleChar2ObjTable<V>, Immutable {

    private static final DoubleChar2ObjTable<?> EMPTY = new ImmutableDoubleChar2ObjTable<>(new DoubleChar2ObjHashTable<>());

    private final DoubleChar2ObjTable<V> delegate;

    private ImmutableDoubleChar2ObjTable(DoubleChar2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleChar2ObjTable<V> of() {
        return (DoubleChar2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleChar2ObjTable<V> copyOf(DoubleChar2ObjTable<V> source) {
        if (source instanceof ImmutableDoubleChar2ObjTable<?> immutable) {
            return (DoubleChar2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleChar2ObjHashTable<V> copy = new DoubleChar2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleChar2ObjTable<>(copy);
    }

    public static <V> DoubleChar2ObjTable<V> wrap(DoubleChar2ObjTable<V> target) {
        if (target instanceof ImmutableDoubleChar2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleChar2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(double row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(double row, char column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(double row, char column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(double row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(double row, char column, DoubleCharFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleCharObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleChar2ObjTableCursor<V> cursor() {
        DoubleChar2ObjTableCursor<V> cursor = delegate.cursor();
        return new DoubleChar2ObjTableCursor<>() {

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
            public char column() {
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
