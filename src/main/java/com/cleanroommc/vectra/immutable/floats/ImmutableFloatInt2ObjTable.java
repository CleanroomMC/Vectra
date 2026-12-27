/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatIntFunction;
import com.cleanroommc.vectra.api.function.FloatIntObjConsumer;
import com.cleanroommc.vectra.api.table.floats.FloatInt2ObjTable;
import com.cleanroommc.vectra.api.table.floats.FloatInt2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatInt2ObjHashTable;

public final class ImmutableFloatInt2ObjTable<V> implements FloatInt2ObjTable<V>, Immutable {

    private static final FloatInt2ObjTable<?> EMPTY = new ImmutableFloatInt2ObjTable<>(new FloatInt2ObjHashTable<>());

    private final FloatInt2ObjTable<V> delegate;

    private ImmutableFloatInt2ObjTable(FloatInt2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatInt2ObjTable<V> of() {
        return (FloatInt2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatInt2ObjTable<V> copyOf(FloatInt2ObjTable<V> source) {
        if (source instanceof ImmutableFloatInt2ObjTable<?> immutable) {
            return (FloatInt2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatInt2ObjHashTable<V> copy = new FloatInt2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatInt2ObjTable<>(copy);
    }

    public static <V> FloatInt2ObjTable<V> wrap(FloatInt2ObjTable<V> target) {
        if (target instanceof ImmutableFloatInt2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatInt2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(float row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(float row, int column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(float row, int column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float row, int column, FloatIntFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatIntObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatInt2ObjTableCursor<V> cursor() {
        FloatInt2ObjTableCursor<V> cursor = delegate.cursor();
        return new FloatInt2ObjTableCursor<>() {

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
            public int column() {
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
