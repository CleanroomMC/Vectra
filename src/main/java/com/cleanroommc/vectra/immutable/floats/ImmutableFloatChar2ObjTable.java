/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatCharFunction;
import com.cleanroommc.vectra.api.function.FloatCharObjConsumer;
import com.cleanroommc.vectra.api.table.floats.FloatChar2ObjTable;
import com.cleanroommc.vectra.api.table.floats.FloatChar2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatChar2ObjHashTable;

public final class ImmutableFloatChar2ObjTable<V> implements FloatChar2ObjTable<V>, Immutable {

    private static final FloatChar2ObjTable<?> EMPTY = new ImmutableFloatChar2ObjTable<>(new FloatChar2ObjHashTable<>());

    private final FloatChar2ObjTable<V> delegate;

    private ImmutableFloatChar2ObjTable(FloatChar2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatChar2ObjTable<V> of() {
        return (FloatChar2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatChar2ObjTable<V> copyOf(FloatChar2ObjTable<V> source) {
        if (source instanceof ImmutableFloatChar2ObjTable<?> immutable) {
            return (FloatChar2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatChar2ObjHashTable<V> copy = new FloatChar2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatChar2ObjTable<>(copy);
    }

    public static <V> FloatChar2ObjTable<V> wrap(FloatChar2ObjTable<V> target) {
        if (target instanceof ImmutableFloatChar2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatChar2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(float row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(float row, char column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(float row, char column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float row, char column, FloatCharFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatCharObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatChar2ObjTableCursor<V> cursor() {
        FloatChar2ObjTableCursor<V> cursor = delegate.cursor();
        return new FloatChar2ObjTableCursor<>() {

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
