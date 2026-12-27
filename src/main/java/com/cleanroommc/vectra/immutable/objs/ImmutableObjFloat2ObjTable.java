/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjFloatFunction;
import com.cleanroommc.vectra.api.function.ObjFloatObjConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjFloat2ObjHashTable;

public final class ImmutableObjFloat2ObjTable<R, V> implements ObjFloat2ObjTable<R, V>, Immutable {

    private static final ObjFloat2ObjTable<?, ?> EMPTY = new ImmutableObjFloat2ObjTable<>(new ObjFloat2ObjHashTable<>());

    private final ObjFloat2ObjTable<R, V> delegate;

    private ImmutableObjFloat2ObjTable(ObjFloat2ObjTable<R, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjFloat2ObjTable<R, V> of() {
        return (ObjFloat2ObjTable<R, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjFloat2ObjTable<R, V> copyOf(ObjFloat2ObjTable<R, V> source) {
        if (source instanceof ImmutableObjFloat2ObjTable<?, ?> immutable) {
            return (ObjFloat2ObjTable<R, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjFloat2ObjHashTable<R, V> copy = new ObjFloat2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjFloat2ObjTable<>(copy);
    }

    public static <R, V> ObjFloat2ObjTable<R, V> wrap(ObjFloat2ObjTable<R, V> target) {
        if (target instanceof ImmutableObjFloat2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjFloat2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(R row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(R row, float column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(R row, float column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(R row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(R row, float column, ObjFloatFunction<? super R, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatObjConsumer<? super R, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjFloat2ObjTableCursor<R, V> cursor() {
        ObjFloat2ObjTableCursor<R, V> cursor = delegate.cursor();
        return new ObjFloat2ObjTableCursor<>() {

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
            public float column() {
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
