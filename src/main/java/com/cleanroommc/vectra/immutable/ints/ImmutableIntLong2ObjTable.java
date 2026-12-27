/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongFunction;
import com.cleanroommc.vectra.api.function.IntLongObjConsumer;
import com.cleanroommc.vectra.api.table.ints.IntLong2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntLong2ObjHashTable;

public final class ImmutableIntLong2ObjTable<V> implements IntLong2ObjTable<V>, Immutable {

    private static final IntLong2ObjTable<?> EMPTY = new ImmutableIntLong2ObjTable<>(new IntLong2ObjHashTable<>());

    private final IntLong2ObjTable<V> delegate;

    private ImmutableIntLong2ObjTable(IntLong2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntLong2ObjTable<V> of() {
        return (IntLong2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntLong2ObjTable<V> copyOf(IntLong2ObjTable<V> source) {
        if (source instanceof ImmutableIntLong2ObjTable<?> immutable) {
            return (IntLong2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntLong2ObjHashTable<V> copy = new IntLong2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntLong2ObjTable<>(copy);
    }

    public static <V> IntLong2ObjTable<V> wrap(IntLong2ObjTable<V> target) {
        if (target instanceof ImmutableIntLong2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntLong2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(int row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(int row, long column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(int row, long column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(int row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(int row, long column, IntLongFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public IntLong2ObjTableCursor<V> cursor() {
        IntLong2ObjTableCursor<V> cursor = delegate.cursor();
        return new IntLong2ObjTableCursor<>() {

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
            public long column() {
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
