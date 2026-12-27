/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatObjFunction;
import com.cleanroommc.vectra.api.function.FloatObjObjConsumer;
import com.cleanroommc.vectra.api.table.floats.FloatObj2ObjTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatObj2ObjHashTable;

public final class ImmutableFloatObj2ObjTable<C, V> implements FloatObj2ObjTable<C, V>, Immutable {

    private static final FloatObj2ObjTable<?, ?> EMPTY = new ImmutableFloatObj2ObjTable<>(new FloatObj2ObjHashTable<>());

    private final FloatObj2ObjTable<C, V> delegate;

    private ImmutableFloatObj2ObjTable(FloatObj2ObjTable<C, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> FloatObj2ObjTable<C, V> of() {
        return (FloatObj2ObjTable<C, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> FloatObj2ObjTable<C, V> copyOf(FloatObj2ObjTable<C, V> source) {
        if (source instanceof ImmutableFloatObj2ObjTable<?, ?> immutable) {
            return (FloatObj2ObjTable<C, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatObj2ObjHashTable<C, V> copy = new FloatObj2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatObj2ObjTable<>(copy);
    }

    public static <C, V> FloatObj2ObjTable<C, V> wrap(FloatObj2ObjTable<C, V> target) {
        if (target instanceof ImmutableFloatObj2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatObj2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(float row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(float row, C column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(float row, C column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float row, C column, FloatObjFunction<? super C, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjObjConsumer<? super C, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatObj2ObjTableCursor<C, V> cursor() {
        FloatObj2ObjTableCursor<C, V> cursor = delegate.cursor();
        return new FloatObj2ObjTableCursor<>() {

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
