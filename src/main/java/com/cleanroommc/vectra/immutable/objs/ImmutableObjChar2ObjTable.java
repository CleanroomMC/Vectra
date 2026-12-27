/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjCharFunction;
import com.cleanroommc.vectra.api.function.ObjCharObjConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjChar2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjChar2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjChar2ObjHashTable;

public final class ImmutableObjChar2ObjTable<R, V> implements ObjChar2ObjTable<R, V>, Immutable {

    private static final ObjChar2ObjTable<?, ?> EMPTY = new ImmutableObjChar2ObjTable<>(new ObjChar2ObjHashTable<>());

    private final ObjChar2ObjTable<R, V> delegate;

    private ImmutableObjChar2ObjTable(ObjChar2ObjTable<R, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjChar2ObjTable<R, V> of() {
        return (ObjChar2ObjTable<R, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjChar2ObjTable<R, V> copyOf(ObjChar2ObjTable<R, V> source) {
        if (source instanceof ImmutableObjChar2ObjTable<?, ?> immutable) {
            return (ObjChar2ObjTable<R, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjChar2ObjHashTable<R, V> copy = new ObjChar2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjChar2ObjTable<>(copy);
    }

    public static <R, V> ObjChar2ObjTable<R, V> wrap(ObjChar2ObjTable<R, V> target) {
        if (target instanceof ImmutableObjChar2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjChar2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(R row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(R row, char column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(R row, char column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(R row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(R row, char column, ObjCharFunction<? super R, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharObjConsumer<? super R, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjChar2ObjTableCursor<R, V> cursor() {
        ObjChar2ObjTableCursor<R, V> cursor = delegate.cursor();
        return new ObjChar2ObjTableCursor<>() {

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
