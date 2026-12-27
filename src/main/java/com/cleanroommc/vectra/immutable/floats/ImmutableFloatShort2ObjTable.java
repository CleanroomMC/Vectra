/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatShortFunction;
import com.cleanroommc.vectra.api.function.FloatShortObjConsumer;
import com.cleanroommc.vectra.api.table.floats.FloatShort2ObjTable;
import com.cleanroommc.vectra.api.table.floats.FloatShort2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatShort2ObjHashTable;

public final class ImmutableFloatShort2ObjTable<V> implements FloatShort2ObjTable<V>, Immutable {

    private static final FloatShort2ObjTable<?> EMPTY = new ImmutableFloatShort2ObjTable<>(new FloatShort2ObjHashTable<>());

    private final FloatShort2ObjTable<V> delegate;

    private ImmutableFloatShort2ObjTable(FloatShort2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatShort2ObjTable<V> of() {
        return (FloatShort2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatShort2ObjTable<V> copyOf(FloatShort2ObjTable<V> source) {
        if (source instanceof ImmutableFloatShort2ObjTable<?> immutable) {
            return (FloatShort2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatShort2ObjHashTable<V> copy = new FloatShort2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatShort2ObjTable<>(copy);
    }

    public static <V> FloatShort2ObjTable<V> wrap(FloatShort2ObjTable<V> target) {
        if (target instanceof ImmutableFloatShort2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatShort2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(float row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(float row, short column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(float row, short column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float row, short column, FloatShortFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatShortObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatShort2ObjTableCursor<V> cursor() {
        FloatShort2ObjTableCursor<V> cursor = delegate.cursor();
        return new FloatShort2ObjTableCursor<>() {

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
