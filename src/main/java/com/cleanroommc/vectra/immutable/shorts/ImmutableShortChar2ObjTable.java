/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortCharFunction;
import com.cleanroommc.vectra.api.function.ShortCharObjConsumer;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2ObjTable;
import com.cleanroommc.vectra.api.table.shorts.ShortChar2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortChar2ObjHashTable;

public final class ImmutableShortChar2ObjTable<V> implements ShortChar2ObjTable<V>, Immutable {

    private static final ShortChar2ObjTable<?> EMPTY = new ImmutableShortChar2ObjTable<>(new ShortChar2ObjHashTable<>());

    private final ShortChar2ObjTable<V> delegate;

    private ImmutableShortChar2ObjTable(ShortChar2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortChar2ObjTable<V> of() {
        return (ShortChar2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortChar2ObjTable<V> copyOf(ShortChar2ObjTable<V> source) {
        if (source instanceof ImmutableShortChar2ObjTable<?> immutable) {
            return (ShortChar2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortChar2ObjHashTable<V> copy = new ShortChar2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortChar2ObjTable<>(copy);
    }

    public static <V> ShortChar2ObjTable<V> wrap(ShortChar2ObjTable<V> target) {
        if (target instanceof ImmutableShortChar2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortChar2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(short row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(short row, char column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(short row, char column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short row, char column, ShortCharFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortCharObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortChar2ObjTableCursor<V> cursor() {
        ShortChar2ObjTableCursor<V> cursor = delegate.cursor();
        return new ShortChar2ObjTableCursor<>() {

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
