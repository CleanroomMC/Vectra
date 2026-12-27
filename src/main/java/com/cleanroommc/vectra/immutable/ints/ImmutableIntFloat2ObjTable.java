/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntFloatFunction;
import com.cleanroommc.vectra.api.function.IntFloatObjConsumer;
import com.cleanroommc.vectra.api.table.ints.IntFloat2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntFloat2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntFloat2ObjHashTable;

public final class ImmutableIntFloat2ObjTable<V> implements IntFloat2ObjTable<V>, Immutable {

    private static final IntFloat2ObjTable<?> EMPTY = new ImmutableIntFloat2ObjTable<>(new IntFloat2ObjHashTable<>());

    private final IntFloat2ObjTable<V> delegate;

    private ImmutableIntFloat2ObjTable(IntFloat2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntFloat2ObjTable<V> of() {
        return (IntFloat2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntFloat2ObjTable<V> copyOf(IntFloat2ObjTable<V> source) {
        if (source instanceof ImmutableIntFloat2ObjTable<?> immutable) {
            return (IntFloat2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntFloat2ObjHashTable<V> copy = new IntFloat2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntFloat2ObjTable<>(copy);
    }

    public static <V> IntFloat2ObjTable<V> wrap(IntFloat2ObjTable<V> target) {
        if (target instanceof ImmutableIntFloat2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntFloat2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(int row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(int row, float column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(int row, float column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(int row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(int row, float column, IntFloatFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public IntFloat2ObjTableCursor<V> cursor() {
        IntFloat2ObjTableCursor<V> cursor = delegate.cursor();
        return new IntFloat2ObjTableCursor<>() {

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
