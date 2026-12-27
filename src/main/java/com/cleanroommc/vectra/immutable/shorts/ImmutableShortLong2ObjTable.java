/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortLongFunction;
import com.cleanroommc.vectra.api.function.ShortLongObjConsumer;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2ObjTable;
import com.cleanroommc.vectra.api.table.shorts.ShortLong2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortLong2ObjHashTable;

public final class ImmutableShortLong2ObjTable<V> implements ShortLong2ObjTable<V>, Immutable {

    private static final ShortLong2ObjTable<?> EMPTY = new ImmutableShortLong2ObjTable<>(new ShortLong2ObjHashTable<>());

    private final ShortLong2ObjTable<V> delegate;

    private ImmutableShortLong2ObjTable(ShortLong2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortLong2ObjTable<V> of() {
        return (ShortLong2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortLong2ObjTable<V> copyOf(ShortLong2ObjTable<V> source) {
        if (source instanceof ImmutableShortLong2ObjTable<?> immutable) {
            return (ShortLong2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortLong2ObjHashTable<V> copy = new ShortLong2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortLong2ObjTable<>(copy);
    }

    public static <V> ShortLong2ObjTable<V> wrap(ShortLong2ObjTable<V> target) {
        if (target instanceof ImmutableShortLong2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortLong2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(short row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(short row, long column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(short row, long column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short row, long column, ShortLongFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortLongObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortLong2ObjTableCursor<V> cursor() {
        ShortLong2ObjTableCursor<V> cursor = delegate.cursor();
        return new ShortLong2ObjTableCursor<>() {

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
