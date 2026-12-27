/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjObjObjConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjObj2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjObj2ObjHashTable;

import java.util.function.BiFunction;

public final class ImmutableObjObj2ObjTable<R, C, V> implements ObjObj2ObjTable<R, C, V>, Immutable {

    private static final ObjObj2ObjTable<?, ?, ?> EMPTY = new ImmutableObjObj2ObjTable<>(new ObjObj2ObjHashTable<>());

    private final ObjObj2ObjTable<R, C, V> delegate;

    private ImmutableObjObj2ObjTable(ObjObj2ObjTable<R, C, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, C, V> ObjObj2ObjTable<R, C, V> of() {
        return (ObjObj2ObjTable<R, C, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, C, V> ObjObj2ObjTable<R, C, V> copyOf(ObjObj2ObjTable<R, C, V> source) {
        if (source instanceof ImmutableObjObj2ObjTable<?, ?, ?> immutable) {
            return (ObjObj2ObjTable<R, C, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjObj2ObjHashTable<R, C, V> copy = new ObjObj2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjObj2ObjTable<>(copy);
    }

    public static <R, C, V> ObjObj2ObjTable<R, C, V> wrap(ObjObj2ObjTable<R, C, V> target) {
        if (target instanceof ImmutableObjObj2ObjTable<?, ?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjObj2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(R row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(R row, C column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(R row, C column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(R row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(R row, C column, BiFunction<? super R, ? super C, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjObjObjConsumer<? super R, ? super C, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjObj2ObjTableCursor<R, C, V> cursor() {
        ObjObj2ObjTableCursor<R, C, V> cursor = delegate.cursor();
        return new ObjObj2ObjTableCursor<>() {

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
            public R row() {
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
