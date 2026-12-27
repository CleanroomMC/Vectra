/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongIntFunction;
import com.cleanroommc.vectra.api.function.LongIntObjConsumer;
import com.cleanroommc.vectra.api.table.longs.LongInt2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongInt2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongInt2ObjHashTable;

public final class ImmutableLongInt2ObjTable<V> implements LongInt2ObjTable<V>, Immutable {

    private static final LongInt2ObjTable<?> EMPTY = new ImmutableLongInt2ObjTable<>(new LongInt2ObjHashTable<>());

    private final LongInt2ObjTable<V> delegate;

    private ImmutableLongInt2ObjTable(LongInt2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongInt2ObjTable<V> of() {
        return (LongInt2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongInt2ObjTable<V> copyOf(LongInt2ObjTable<V> source) {
        if (source instanceof ImmutableLongInt2ObjTable<?> immutable) {
            return (LongInt2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongInt2ObjHashTable<V> copy = new LongInt2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongInt2ObjTable<>(copy);
    }

    public static <V> LongInt2ObjTable<V> wrap(LongInt2ObjTable<V> target) {
        if (target instanceof ImmutableLongInt2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongInt2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(long row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(long row, int column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(long row, int column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(long row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(long row, int column, LongIntFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongIntObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public LongInt2ObjTableCursor<V> cursor() {
        LongInt2ObjTableCursor<V> cursor = delegate.cursor();
        return new LongInt2ObjTableCursor<>() {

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
