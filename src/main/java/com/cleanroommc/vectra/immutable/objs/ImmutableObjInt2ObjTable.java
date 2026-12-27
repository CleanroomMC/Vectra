/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntFunction;
import com.cleanroommc.vectra.api.function.ObjIntObjConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjInt2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjInt2ObjHashTable;

public final class ImmutableObjInt2ObjTable<R, V> implements ObjInt2ObjTable<R, V>, Immutable {

    private static final ObjInt2ObjTable<?, ?> EMPTY = new ImmutableObjInt2ObjTable<>(new ObjInt2ObjHashTable<>());

    private final ObjInt2ObjTable<R, V> delegate;

    private ImmutableObjInt2ObjTable(ObjInt2ObjTable<R, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjInt2ObjTable<R, V> of() {
        return (ObjInt2ObjTable<R, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjInt2ObjTable<R, V> copyOf(ObjInt2ObjTable<R, V> source) {
        if (source instanceof ImmutableObjInt2ObjTable<?, ?> immutable) {
            return (ObjInt2ObjTable<R, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjInt2ObjHashTable<R, V> copy = new ObjInt2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjInt2ObjTable<>(copy);
    }

    public static <R, V> ObjInt2ObjTable<R, V> wrap(ObjInt2ObjTable<R, V> target) {
        if (target instanceof ImmutableObjInt2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjInt2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(R row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(R row, int column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(R row, int column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(R row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(R row, int column, ObjIntFunction<? super R, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntObjConsumer<? super R, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjInt2ObjTableCursor<R, V> cursor() {
        ObjInt2ObjTableCursor<R, V> cursor = delegate.cursor();
        return new ObjInt2ObjTableCursor<>() {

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
