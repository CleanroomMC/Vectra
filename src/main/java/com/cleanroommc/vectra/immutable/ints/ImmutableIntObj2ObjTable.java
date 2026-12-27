/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjFunction;
import com.cleanroommc.vectra.api.function.IntObjObjConsumer;
import com.cleanroommc.vectra.api.table.ints.IntObj2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntObj2ObjHashTable;

public final class ImmutableIntObj2ObjTable<C, V> implements IntObj2ObjTable<C, V>, Immutable {

    private static final IntObj2ObjTable<?, ?> EMPTY = new ImmutableIntObj2ObjTable<>(new IntObj2ObjHashTable<>());

    private final IntObj2ObjTable<C, V> delegate;

    private ImmutableIntObj2ObjTable(IntObj2ObjTable<C, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> IntObj2ObjTable<C, V> of() {
        return (IntObj2ObjTable<C, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> IntObj2ObjTable<C, V> copyOf(IntObj2ObjTable<C, V> source) {
        if (source instanceof ImmutableIntObj2ObjTable<?, ?> immutable) {
            return (IntObj2ObjTable<C, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntObj2ObjHashTable<C, V> copy = new IntObj2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntObj2ObjTable<>(copy);
    }

    public static <C, V> IntObj2ObjTable<C, V> wrap(IntObj2ObjTable<C, V> target) {
        if (target instanceof ImmutableIntObj2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntObj2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(int row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(int row, C column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(int row, C column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(int row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(int row, C column, IntObjFunction<? super C, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjObjConsumer<? super C, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public IntObj2ObjTableCursor<C, V> cursor() {
        IntObj2ObjTableCursor<C, V> cursor = delegate.cursor();
        return new IntObj2ObjTableCursor<>() {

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
