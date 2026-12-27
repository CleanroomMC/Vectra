/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntShortFunction;
import com.cleanroommc.vectra.api.function.IntShortObjConsumer;
import com.cleanroommc.vectra.api.table.ints.IntShort2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntShort2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntShort2ObjHashTable;

public final class ImmutableIntShort2ObjTable<V> implements IntShort2ObjTable<V>, Immutable {

    private static final IntShort2ObjTable<?> EMPTY = new ImmutableIntShort2ObjTable<>(new IntShort2ObjHashTable<>());

    private final IntShort2ObjTable<V> delegate;

    private ImmutableIntShort2ObjTable(IntShort2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntShort2ObjTable<V> of() {
        return (IntShort2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntShort2ObjTable<V> copyOf(IntShort2ObjTable<V> source) {
        if (source instanceof ImmutableIntShort2ObjTable<?> immutable) {
            return (IntShort2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntShort2ObjHashTable<V> copy = new IntShort2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntShort2ObjTable<>(copy);
    }

    public static <V> IntShort2ObjTable<V> wrap(IntShort2ObjTable<V> target) {
        if (target instanceof ImmutableIntShort2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntShort2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(int row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(int row, short column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(int row, short column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(int row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(int row, short column, IntShortFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public IntShort2ObjTableCursor<V> cursor() {
        IntShort2ObjTableCursor<V> cursor = delegate.cursor();
        return new IntShort2ObjTableCursor<>() {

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
            public short column() {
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
