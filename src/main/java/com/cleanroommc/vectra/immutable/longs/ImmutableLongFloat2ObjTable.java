/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongFloatFunction;
import com.cleanroommc.vectra.api.function.LongFloatObjConsumer;
import com.cleanroommc.vectra.api.table.longs.LongFloat2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongFloat2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongFloat2ObjHashTable;

public final class ImmutableLongFloat2ObjTable<V> implements LongFloat2ObjTable<V>, Immutable {

    private static final LongFloat2ObjTable<?> EMPTY = new ImmutableLongFloat2ObjTable<>(new LongFloat2ObjHashTable<>());

    private final LongFloat2ObjTable<V> delegate;

    private ImmutableLongFloat2ObjTable(LongFloat2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongFloat2ObjTable<V> of() {
        return (LongFloat2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongFloat2ObjTable<V> copyOf(LongFloat2ObjTable<V> source) {
        if (source instanceof ImmutableLongFloat2ObjTable<?> immutable) {
            return (LongFloat2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongFloat2ObjHashTable<V> copy = new LongFloat2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongFloat2ObjTable<>(copy);
    }

    public static <V> LongFloat2ObjTable<V> wrap(LongFloat2ObjTable<V> target) {
        if (target instanceof ImmutableLongFloat2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongFloat2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(long row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(long row, float column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(long row, float column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(long row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(long row, float column, LongFloatFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public LongFloat2ObjTableCursor<V> cursor() {
        LongFloat2ObjTableCursor<V> cursor = delegate.cursor();
        return new LongFloat2ObjTableCursor<>() {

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
            public long row() {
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
