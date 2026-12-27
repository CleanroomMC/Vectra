/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongDoubleFunction;
import com.cleanroommc.vectra.api.function.LongDoubleObjConsumer;
import com.cleanroommc.vectra.api.table.longs.LongDouble2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongDouble2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongDouble2ObjHashTable;

public final class ImmutableLongDouble2ObjTable<V> implements LongDouble2ObjTable<V>, Immutable {

    private static final LongDouble2ObjTable<?> EMPTY = new ImmutableLongDouble2ObjTable<>(new LongDouble2ObjHashTable<>());

    private final LongDouble2ObjTable<V> delegate;

    private ImmutableLongDouble2ObjTable(LongDouble2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongDouble2ObjTable<V> of() {
        return (LongDouble2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongDouble2ObjTable<V> copyOf(LongDouble2ObjTable<V> source) {
        if (source instanceof ImmutableLongDouble2ObjTable<?> immutable) {
            return (LongDouble2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongDouble2ObjHashTable<V> copy = new LongDouble2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongDouble2ObjTable<>(copy);
    }

    public static <V> LongDouble2ObjTable<V> wrap(LongDouble2ObjTable<V> target) {
        if (target instanceof ImmutableLongDouble2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongDouble2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(long row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(long row, double column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(long row, double column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(long row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(long row, double column, LongDoubleFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public LongDouble2ObjTableCursor<V> cursor() {
        LongDouble2ObjTableCursor<V> cursor = delegate.cursor();
        return new LongDouble2ObjTableCursor<>() {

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
            public double column() {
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
