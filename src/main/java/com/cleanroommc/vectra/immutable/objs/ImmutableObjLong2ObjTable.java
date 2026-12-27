/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongFunction;
import com.cleanroommc.vectra.api.function.ObjLongObjConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjLong2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjLong2ObjHashTable;

public final class ImmutableObjLong2ObjTable<R, V> implements ObjLong2ObjTable<R, V>, Immutable {

    private static final ObjLong2ObjTable<?, ?> EMPTY = new ImmutableObjLong2ObjTable<>(new ObjLong2ObjHashTable<>());

    private final ObjLong2ObjTable<R, V> delegate;

    private ImmutableObjLong2ObjTable(ObjLong2ObjTable<R, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjLong2ObjTable<R, V> of() {
        return (ObjLong2ObjTable<R, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjLong2ObjTable<R, V> copyOf(ObjLong2ObjTable<R, V> source) {
        if (source instanceof ImmutableObjLong2ObjTable<?, ?> immutable) {
            return (ObjLong2ObjTable<R, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjLong2ObjHashTable<R, V> copy = new ObjLong2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjLong2ObjTable<>(copy);
    }

    public static <R, V> ObjLong2ObjTable<R, V> wrap(ObjLong2ObjTable<R, V> target) {
        if (target instanceof ImmutableObjLong2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjLong2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(R row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(R row, long column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(R row, long column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(R row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(R row, long column, ObjLongFunction<? super R, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongObjConsumer<? super R, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjLong2ObjTableCursor<R, V> cursor() {
        ObjLong2ObjTableCursor<R, V> cursor = delegate.cursor();
        return new ObjLong2ObjTableCursor<>() {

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
