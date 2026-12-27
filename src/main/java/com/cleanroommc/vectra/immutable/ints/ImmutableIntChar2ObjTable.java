/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntCharFunction;
import com.cleanroommc.vectra.api.function.IntCharObjConsumer;
import com.cleanroommc.vectra.api.table.ints.IntChar2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntChar2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntChar2ObjHashTable;

public final class ImmutableIntChar2ObjTable<V> implements IntChar2ObjTable<V>, Immutable {

    private static final IntChar2ObjTable<?> EMPTY = new ImmutableIntChar2ObjTable<>(new IntChar2ObjHashTable<>());

    private final IntChar2ObjTable<V> delegate;

    private ImmutableIntChar2ObjTable(IntChar2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntChar2ObjTable<V> of() {
        return (IntChar2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntChar2ObjTable<V> copyOf(IntChar2ObjTable<V> source) {
        if (source instanceof ImmutableIntChar2ObjTable<?> immutable) {
            return (IntChar2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntChar2ObjHashTable<V> copy = new IntChar2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntChar2ObjTable<>(copy);
    }

    public static <V> IntChar2ObjTable<V> wrap(IntChar2ObjTable<V> target) {
        if (target instanceof ImmutableIntChar2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntChar2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(int row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(int row, char column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(int row, char column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(int row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(int row, char column, IntCharFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public IntChar2ObjTableCursor<V> cursor() {
        IntChar2ObjTableCursor<V> cursor = delegate.cursor();
        return new IntChar2ObjTableCursor<>() {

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
