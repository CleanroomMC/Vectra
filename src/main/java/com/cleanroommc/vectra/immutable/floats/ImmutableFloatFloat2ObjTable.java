/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatFloatFunction;
import com.cleanroommc.vectra.api.function.FloatFloatObjConsumer;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2ObjTable;
import com.cleanroommc.vectra.api.table.floats.FloatFloat2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatFloat2ObjHashTable;

public final class ImmutableFloatFloat2ObjTable<V> implements FloatFloat2ObjTable<V>, Immutable {

    private static final FloatFloat2ObjTable<?> EMPTY = new ImmutableFloatFloat2ObjTable<>(new FloatFloat2ObjHashTable<>());

    private final FloatFloat2ObjTable<V> delegate;

    private ImmutableFloatFloat2ObjTable(FloatFloat2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatFloat2ObjTable<V> of() {
        return (FloatFloat2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatFloat2ObjTable<V> copyOf(FloatFloat2ObjTable<V> source) {
        if (source instanceof ImmutableFloatFloat2ObjTable<?> immutable) {
            return (FloatFloat2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatFloat2ObjHashTable<V> copy = new FloatFloat2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatFloat2ObjTable<>(copy);
    }

    public static <V> FloatFloat2ObjTable<V> wrap(FloatFloat2ObjTable<V> target) {
        if (target instanceof ImmutableFloatFloat2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatFloat2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(float row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(float row, float column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(float row, float column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float row, float column, FloatFloatFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatFloatObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatFloat2ObjTableCursor<V> cursor() {
        FloatFloat2ObjTableCursor<V> cursor = delegate.cursor();
        return new FloatFloat2ObjTableCursor<>() {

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
