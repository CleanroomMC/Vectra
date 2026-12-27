/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortObjFunction;
import com.cleanroommc.vectra.api.function.ShortObjObjConsumer;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2ObjTable;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortObj2ObjHashTable;

public final class ImmutableShortObj2ObjTable<C, V> implements ShortObj2ObjTable<C, V>, Immutable {

    private static final ShortObj2ObjTable<?, ?> EMPTY = new ImmutableShortObj2ObjTable<>(new ShortObj2ObjHashTable<>());

    private final ShortObj2ObjTable<C, V> delegate;

    private ImmutableShortObj2ObjTable(ShortObj2ObjTable<C, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> ShortObj2ObjTable<C, V> of() {
        return (ShortObj2ObjTable<C, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> ShortObj2ObjTable<C, V> copyOf(ShortObj2ObjTable<C, V> source) {
        if (source instanceof ImmutableShortObj2ObjTable<?, ?> immutable) {
            return (ShortObj2ObjTable<C, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortObj2ObjHashTable<C, V> copy = new ShortObj2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortObj2ObjTable<>(copy);
    }

    public static <C, V> ShortObj2ObjTable<C, V> wrap(ShortObj2ObjTable<C, V> target) {
        if (target instanceof ImmutableShortObj2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortObj2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(short row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(short row, C column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(short row, C column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short row, C column, ShortObjFunction<? super C, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjObjConsumer<? super C, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortObj2ObjTableCursor<C, V> cursor() {
        ShortObj2ObjTableCursor<C, V> cursor = delegate.cursor();
        return new ShortObj2ObjTableCursor<>() {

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
            public C column() {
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
