/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleLongFunction;
import com.cleanroommc.vectra.api.function.DoubleLongObjConsumer;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2ObjTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleLong2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleLong2ObjHashTable;

public final class ImmutableDoubleLong2ObjTable<V> implements DoubleLong2ObjTable<V>, Immutable {

    private static final DoubleLong2ObjTable<?> EMPTY = new ImmutableDoubleLong2ObjTable<>(new DoubleLong2ObjHashTable<>());

    private final DoubleLong2ObjTable<V> delegate;

    private ImmutableDoubleLong2ObjTable(DoubleLong2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleLong2ObjTable<V> of() {
        return (DoubleLong2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleLong2ObjTable<V> copyOf(DoubleLong2ObjTable<V> source) {
        if (source instanceof ImmutableDoubleLong2ObjTable<?> immutable) {
            return (DoubleLong2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleLong2ObjHashTable<V> copy = new DoubleLong2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleLong2ObjTable<>(copy);
    }

    public static <V> DoubleLong2ObjTable<V> wrap(DoubleLong2ObjTable<V> target) {
        if (target instanceof ImmutableDoubleLong2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleLong2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(double row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(double row, long column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(double row, long column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(double row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(double row, long column, DoubleLongFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleLongObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleLong2ObjTableCursor<V> cursor() {
        DoubleLong2ObjTableCursor<V> cursor = delegate.cursor();
        return new DoubleLong2ObjTableCursor<>() {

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
