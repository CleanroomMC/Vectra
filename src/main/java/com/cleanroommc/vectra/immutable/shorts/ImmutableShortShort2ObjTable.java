/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortShortFunction;
import com.cleanroommc.vectra.api.function.ShortShortObjConsumer;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2ObjTable;
import com.cleanroommc.vectra.api.table.shorts.ShortShort2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortShort2ObjHashTable;

public final class ImmutableShortShort2ObjTable<V> implements ShortShort2ObjTable<V>, Immutable {

    private static final ShortShort2ObjTable<?> EMPTY = new ImmutableShortShort2ObjTable<>(new ShortShort2ObjHashTable<>());

    private final ShortShort2ObjTable<V> delegate;

    private ImmutableShortShort2ObjTable(ShortShort2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortShort2ObjTable<V> of() {
        return (ShortShort2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortShort2ObjTable<V> copyOf(ShortShort2ObjTable<V> source) {
        if (source instanceof ImmutableShortShort2ObjTable<?> immutable) {
            return (ShortShort2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortShort2ObjHashTable<V> copy = new ShortShort2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortShort2ObjTable<>(copy);
    }

    public static <V> ShortShort2ObjTable<V> wrap(ShortShort2ObjTable<V> target) {
        if (target instanceof ImmutableShortShort2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortShort2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(short row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(short row, short column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(short row, short column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short row, short column, ShortShortFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortShortObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortShort2ObjTableCursor<V> cursor() {
        ShortShort2ObjTableCursor<V> cursor = delegate.cursor();
        return new ShortShort2ObjTableCursor<>() {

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
