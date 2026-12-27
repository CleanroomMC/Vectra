/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongLongFunction;
import com.cleanroommc.vectra.api.function.LongLongObjConsumer;
import com.cleanroommc.vectra.api.table.longs.LongLong2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongLong2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongLong2ObjHashTable;

public final class ImmutableLongLong2ObjTable<V> implements LongLong2ObjTable<V>, Immutable {

    private static final LongLong2ObjTable<?> EMPTY = new ImmutableLongLong2ObjTable<>(new LongLong2ObjHashTable<>());

    private final LongLong2ObjTable<V> delegate;

    private ImmutableLongLong2ObjTable(LongLong2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongLong2ObjTable<V> of() {
        return (LongLong2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongLong2ObjTable<V> copyOf(LongLong2ObjTable<V> source) {
        if (source instanceof ImmutableLongLong2ObjTable<?> immutable) {
            return (LongLong2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongLong2ObjHashTable<V> copy = new LongLong2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongLong2ObjTable<>(copy);
    }

    public static <V> LongLong2ObjTable<V> wrap(LongLong2ObjTable<V> target) {
        if (target instanceof ImmutableLongLong2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongLong2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(long row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(long row, long column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(long row, long column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(long row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(long row, long column, LongLongFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongLongObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public LongLong2ObjTableCursor<V> cursor() {
        LongLong2ObjTableCursor<V> cursor = delegate.cursor();
        return new LongLong2ObjTableCursor<>() {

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
