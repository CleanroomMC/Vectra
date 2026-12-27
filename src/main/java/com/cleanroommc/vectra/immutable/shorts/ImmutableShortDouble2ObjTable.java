/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortDoubleFunction;
import com.cleanroommc.vectra.api.function.ShortDoubleObjConsumer;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2ObjTable;
import com.cleanroommc.vectra.api.table.shorts.ShortDouble2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortDouble2ObjHashTable;

public final class ImmutableShortDouble2ObjTable<V> implements ShortDouble2ObjTable<V>, Immutable {

    private static final ShortDouble2ObjTable<?> EMPTY = new ImmutableShortDouble2ObjTable<>(new ShortDouble2ObjHashTable<>());

    private final ShortDouble2ObjTable<V> delegate;

    private ImmutableShortDouble2ObjTable(ShortDouble2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortDouble2ObjTable<V> of() {
        return (ShortDouble2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortDouble2ObjTable<V> copyOf(ShortDouble2ObjTable<V> source) {
        if (source instanceof ImmutableShortDouble2ObjTable<?> immutable) {
            return (ShortDouble2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortDouble2ObjHashTable<V> copy = new ShortDouble2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortDouble2ObjTable<>(copy);
    }

    public static <V> ShortDouble2ObjTable<V> wrap(ShortDouble2ObjTable<V> target) {
        if (target instanceof ImmutableShortDouble2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortDouble2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(short row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(short row, double column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(short row, double column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short row, double column, ShortDoubleFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortDoubleObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortDouble2ObjTableCursor<V> cursor() {
        ShortDouble2ObjTableCursor<V> cursor = delegate.cursor();
        return new ShortDouble2ObjTableCursor<>() {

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
