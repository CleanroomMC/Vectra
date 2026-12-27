/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongCharFunction;
import com.cleanroommc.vectra.api.function.LongCharObjConsumer;
import com.cleanroommc.vectra.api.table.longs.LongChar2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongChar2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongChar2ObjHashTable;

public final class ImmutableLongChar2ObjTable<V> implements LongChar2ObjTable<V>, Immutable {

    private static final LongChar2ObjTable<?> EMPTY = new ImmutableLongChar2ObjTable<>(new LongChar2ObjHashTable<>());

    private final LongChar2ObjTable<V> delegate;

    private ImmutableLongChar2ObjTable(LongChar2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongChar2ObjTable<V> of() {
        return (LongChar2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongChar2ObjTable<V> copyOf(LongChar2ObjTable<V> source) {
        if (source instanceof ImmutableLongChar2ObjTable<?> immutable) {
            return (LongChar2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongChar2ObjHashTable<V> copy = new LongChar2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongChar2ObjTable<>(copy);
    }

    public static <V> LongChar2ObjTable<V> wrap(LongChar2ObjTable<V> target) {
        if (target instanceof ImmutableLongChar2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongChar2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(long row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(long row, char column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(long row, char column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(long row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(long row, char column, LongCharFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public LongChar2ObjTableCursor<V> cursor() {
        LongChar2ObjTableCursor<V> cursor = delegate.cursor();
        return new LongChar2ObjTableCursor<>() {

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
