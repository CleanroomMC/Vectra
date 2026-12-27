/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortIntFunction;
import com.cleanroommc.vectra.api.function.ShortIntObjConsumer;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2ObjTable;
import com.cleanroommc.vectra.api.table.shorts.ShortInt2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortInt2ObjHashTable;

public final class ImmutableShortInt2ObjTable<V> implements ShortInt2ObjTable<V>, Immutable {

    private static final ShortInt2ObjTable<?> EMPTY = new ImmutableShortInt2ObjTable<>(new ShortInt2ObjHashTable<>());

    private final ShortInt2ObjTable<V> delegate;

    private ImmutableShortInt2ObjTable(ShortInt2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortInt2ObjTable<V> of() {
        return (ShortInt2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortInt2ObjTable<V> copyOf(ShortInt2ObjTable<V> source) {
        if (source instanceof ImmutableShortInt2ObjTable<?> immutable) {
            return (ShortInt2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortInt2ObjHashTable<V> copy = new ShortInt2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortInt2ObjTable<>(copy);
    }

    public static <V> ShortInt2ObjTable<V> wrap(ShortInt2ObjTable<V> target) {
        if (target instanceof ImmutableShortInt2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortInt2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(short row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(short row, int column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(short row, int column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short row, int column, ShortIntFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortIntObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortInt2ObjTableCursor<V> cursor() {
        ShortInt2ObjTableCursor<V> cursor = delegate.cursor();
        return new ShortInt2ObjTableCursor<>() {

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
