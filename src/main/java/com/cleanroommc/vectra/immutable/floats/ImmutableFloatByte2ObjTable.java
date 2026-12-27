/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatByteFunction;
import com.cleanroommc.vectra.api.function.FloatByteObjConsumer;
import com.cleanroommc.vectra.api.table.floats.FloatByte2ObjTable;
import com.cleanroommc.vectra.api.table.floats.FloatByte2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatByte2ObjHashTable;

public final class ImmutableFloatByte2ObjTable<V> implements FloatByte2ObjTable<V>, Immutable {

    private static final FloatByte2ObjTable<?> EMPTY = new ImmutableFloatByte2ObjTable<>(new FloatByte2ObjHashTable<>());

    private final FloatByte2ObjTable<V> delegate;

    private ImmutableFloatByte2ObjTable(FloatByte2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatByte2ObjTable<V> of() {
        return (FloatByte2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> FloatByte2ObjTable<V> copyOf(FloatByte2ObjTable<V> source) {
        if (source instanceof ImmutableFloatByte2ObjTable<?> immutable) {
            return (FloatByte2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatByte2ObjHashTable<V> copy = new FloatByte2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatByte2ObjTable<>(copy);
    }

    public static <V> FloatByte2ObjTable<V> wrap(FloatByte2ObjTable<V> target) {
        if (target instanceof ImmutableFloatByte2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatByte2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(float row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(float row, byte column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(float row, byte column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(float row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(float row, byte column, FloatByteFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatByteObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatByte2ObjTableCursor<V> cursor() {
        FloatByte2ObjTableCursor<V> cursor = delegate.cursor();
        return new FloatByte2ObjTableCursor<>() {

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
            public byte column() {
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
