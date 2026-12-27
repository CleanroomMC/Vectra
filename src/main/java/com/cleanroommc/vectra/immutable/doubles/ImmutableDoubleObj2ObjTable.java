/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjFunction;
import com.cleanroommc.vectra.api.function.DoubleObjObjConsumer;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2ObjTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleObj2ObjHashTable;

public final class ImmutableDoubleObj2ObjTable<C, V> implements DoubleObj2ObjTable<C, V>, Immutable {

    private static final DoubleObj2ObjTable<?, ?> EMPTY = new ImmutableDoubleObj2ObjTable<>(new DoubleObj2ObjHashTable<>());

    private final DoubleObj2ObjTable<C, V> delegate;

    private ImmutableDoubleObj2ObjTable(DoubleObj2ObjTable<C, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> DoubleObj2ObjTable<C, V> of() {
        return (DoubleObj2ObjTable<C, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> DoubleObj2ObjTable<C, V> copyOf(DoubleObj2ObjTable<C, V> source) {
        if (source instanceof ImmutableDoubleObj2ObjTable<?, ?> immutable) {
            return (DoubleObj2ObjTable<C, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleObj2ObjHashTable<C, V> copy = new DoubleObj2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleObj2ObjTable<>(copy);
    }

    public static <C, V> DoubleObj2ObjTable<C, V> wrap(DoubleObj2ObjTable<C, V> target) {
        if (target instanceof ImmutableDoubleObj2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleObj2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(double row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(double row, C column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(double row, C column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(double row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(double row, C column, DoubleObjFunction<? super C, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjObjConsumer<? super C, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleObj2ObjTableCursor<C, V> cursor() {
        DoubleObj2ObjTableCursor<C, V> cursor = delegate.cursor();
        return new DoubleObj2ObjTableCursor<>() {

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
