/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleFunction;
import com.cleanroommc.vectra.api.function.IntDoubleObjConsumer;
import com.cleanroommc.vectra.api.table.ints.IntDouble2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntDouble2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntDouble2ObjHashTable;

public final class ImmutableIntDouble2ObjTable<V> implements IntDouble2ObjTable<V>, Immutable {

    private static final IntDouble2ObjTable<?> EMPTY = new ImmutableIntDouble2ObjTable<>(new IntDouble2ObjHashTable<>());

    private final IntDouble2ObjTable<V> delegate;

    private ImmutableIntDouble2ObjTable(IntDouble2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntDouble2ObjTable<V> of() {
        return (IntDouble2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntDouble2ObjTable<V> copyOf(IntDouble2ObjTable<V> source) {
        if (source instanceof ImmutableIntDouble2ObjTable<?> immutable) {
            return (IntDouble2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntDouble2ObjHashTable<V> copy = new IntDouble2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntDouble2ObjTable<>(copy);
    }

    public static <V> IntDouble2ObjTable<V> wrap(IntDouble2ObjTable<V> target) {
        if (target instanceof ImmutableIntDouble2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntDouble2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(int row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(int row, double column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(int row, double column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(int row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(int row, double column, IntDoubleFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public IntDouble2ObjTableCursor<V> cursor() {
        IntDouble2ObjTableCursor<V> cursor = delegate.cursor();
        return new IntDouble2ObjTableCursor<>() {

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
