/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatDoubleFunction;
import com.cleanroommc.vectra.api.function.FloatDoubleObjConsumer;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2ObjTable;
import com.cleanroommc.vectra.api.table.floats.FloatDouble2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatDouble2ObjHashTable;

public final class ImmutableFloatDouble2ObjTable<V> implements FloatDouble2ObjTable<V>, Immutable {

    private static final FloatDouble2ObjTable<?> EMPTY = new ImmutableFloatDouble2ObjTable<>(new FloatDouble2ObjHashTable<>());

    private final FloatDouble2ObjTable<V> delegate;

    private ImmutableFloatDouble2ObjTable(FloatDouble2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatDouble2ObjTable<V> of() {
        return (FloatDouble2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatDouble2ObjTable<V> copyOf(FloatDouble2ObjTable<V> source) {
        if (source instanceof ImmutableFloatDouble2ObjTable<?> immutable) {
            return (FloatDouble2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatDouble2ObjHashTable<V> copy = new FloatDouble2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatDouble2ObjTable<>(copy);
    }

    public static <V> FloatDouble2ObjTable<V> wrap(FloatDouble2ObjTable<V> target) {
        if (target instanceof ImmutableFloatDouble2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatDouble2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(float row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(float row, double column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(float row, double column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float row, double column, FloatDoubleFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatDoubleObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatDouble2ObjTableCursor<V> cursor() {
        FloatDouble2ObjTableCursor<V> cursor = delegate.cursor();
        return new FloatDouble2ObjTableCursor<>() {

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
