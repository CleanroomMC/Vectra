/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortFloatFunction;
import com.cleanroommc.vectra.api.function.ShortFloatObjConsumer;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2ObjTable;
import com.cleanroommc.vectra.api.table.shorts.ShortFloat2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortFloat2ObjHashTable;

public final class ImmutableShortFloat2ObjTable<V> implements ShortFloat2ObjTable<V>, Immutable {

    private static final ShortFloat2ObjTable<?> EMPTY = new ImmutableShortFloat2ObjTable<>(new ShortFloat2ObjHashTable<>());

    private final ShortFloat2ObjTable<V> delegate;

    private ImmutableShortFloat2ObjTable(ShortFloat2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortFloat2ObjTable<V> of() {
        return (ShortFloat2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortFloat2ObjTable<V> copyOf(ShortFloat2ObjTable<V> source) {
        if (source instanceof ImmutableShortFloat2ObjTable<?> immutable) {
            return (ShortFloat2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortFloat2ObjHashTable<V> copy = new ShortFloat2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortFloat2ObjTable<>(copy);
    }

    public static <V> ShortFloat2ObjTable<V> wrap(ShortFloat2ObjTable<V> target) {
        if (target instanceof ImmutableShortFloat2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortFloat2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(short row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(short row, float column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(short row, float column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short row, float column, ShortFloatFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortFloatObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortFloat2ObjTableCursor<V> cursor() {
        ShortFloat2ObjTableCursor<V> cursor = delegate.cursor();
        return new ShortFloat2ObjTableCursor<>() {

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
            public short row() {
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
