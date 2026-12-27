/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatLongFunction;
import com.cleanroommc.vectra.api.function.FloatLongObjConsumer;
import com.cleanroommc.vectra.api.table.floats.FloatLong2ObjTable;
import com.cleanroommc.vectra.api.table.floats.FloatLong2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatLong2ObjHashTable;

public final class ImmutableFloatLong2ObjTable<V> implements FloatLong2ObjTable<V>, Immutable {

    private static final FloatLong2ObjTable<?> EMPTY = new ImmutableFloatLong2ObjTable<>(new FloatLong2ObjHashTable<>());

    private final FloatLong2ObjTable<V> delegate;

    private ImmutableFloatLong2ObjTable(FloatLong2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatLong2ObjTable<V> of() {
        return (FloatLong2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatLong2ObjTable<V> copyOf(FloatLong2ObjTable<V> source) {
        if (source instanceof ImmutableFloatLong2ObjTable<?> immutable) {
            return (FloatLong2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatLong2ObjHashTable<V> copy = new FloatLong2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatLong2ObjTable<>(copy);
    }

    public static <V> FloatLong2ObjTable<V> wrap(FloatLong2ObjTable<V> target) {
        if (target instanceof ImmutableFloatLong2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatLong2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(float row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(float row, long column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(float row, long column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float row, long column, FloatLongFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatLongObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatLong2ObjTableCursor<V> cursor() {
        FloatLong2ObjTableCursor<V> cursor = delegate.cursor();
        return new FloatLong2ObjTableCursor<>() {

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
            public float row() {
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
