/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongShortFunction;
import com.cleanroommc.vectra.api.function.LongShortObjConsumer;
import com.cleanroommc.vectra.api.table.longs.LongShort2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongShort2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongShort2ObjHashTable;

public final class ImmutableLongShort2ObjTable<V> implements LongShort2ObjTable<V>, Immutable {

    private static final LongShort2ObjTable<?> EMPTY = new ImmutableLongShort2ObjTable<>(new LongShort2ObjHashTable<>());

    private final LongShort2ObjTable<V> delegate;

    private ImmutableLongShort2ObjTable(LongShort2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongShort2ObjTable<V> of() {
        return (LongShort2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongShort2ObjTable<V> copyOf(LongShort2ObjTable<V> source) {
        if (source instanceof ImmutableLongShort2ObjTable<?> immutable) {
            return (LongShort2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongShort2ObjHashTable<V> copy = new LongShort2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongShort2ObjTable<>(copy);
    }

    public static <V> LongShort2ObjTable<V> wrap(LongShort2ObjTable<V> target) {
        if (target instanceof ImmutableLongShort2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongShort2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(long row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(long row, short column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(long row, short column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(long row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(long row, short column, LongShortFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public LongShort2ObjTableCursor<V> cursor() {
        LongShort2ObjTableCursor<V> cursor = delegate.cursor();
        return new LongShort2ObjTableCursor<>() {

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
