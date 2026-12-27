/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongObjFunction;
import com.cleanroommc.vectra.api.function.LongObjObjConsumer;
import com.cleanroommc.vectra.api.table.longs.LongObj2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongObj2ObjHashTable;

public final class ImmutableLongObj2ObjTable<C, V> implements LongObj2ObjTable<C, V>, Immutable {

    private static final LongObj2ObjTable<?, ?> EMPTY = new ImmutableLongObj2ObjTable<>(new LongObj2ObjHashTable<>());

    private final LongObj2ObjTable<C, V> delegate;

    private ImmutableLongObj2ObjTable(LongObj2ObjTable<C, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> LongObj2ObjTable<C, V> of() {
        return (LongObj2ObjTable<C, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> LongObj2ObjTable<C, V> copyOf(LongObj2ObjTable<C, V> source) {
        if (source instanceof ImmutableLongObj2ObjTable<?, ?> immutable) {
            return (LongObj2ObjTable<C, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongObj2ObjHashTable<C, V> copy = new LongObj2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongObj2ObjTable<>(copy);
    }

    public static <C, V> LongObj2ObjTable<C, V> wrap(LongObj2ObjTable<C, V> target) {
        if (target instanceof ImmutableLongObj2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongObj2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(long row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(long row, C column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(long row, C column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(long row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(long row, C column, LongObjFunction<? super C, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjObjConsumer<? super C, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public LongObj2ObjTableCursor<C, V> cursor() {
        LongObj2ObjTableCursor<C, V> cursor = delegate.cursor();
        return new LongObj2ObjTableCursor<>() {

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
