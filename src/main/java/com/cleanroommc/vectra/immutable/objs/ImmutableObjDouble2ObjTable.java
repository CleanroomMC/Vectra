/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleFunction;
import com.cleanroommc.vectra.api.function.ObjDoubleObjConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjDouble2ObjHashTable;

public final class ImmutableObjDouble2ObjTable<R, V> implements ObjDouble2ObjTable<R, V>, Immutable {

    private static final ObjDouble2ObjTable<?, ?> EMPTY = new ImmutableObjDouble2ObjTable<>(new ObjDouble2ObjHashTable<>());

    private final ObjDouble2ObjTable<R, V> delegate;

    private ImmutableObjDouble2ObjTable(ObjDouble2ObjTable<R, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjDouble2ObjTable<R, V> of() {
        return (ObjDouble2ObjTable<R, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjDouble2ObjTable<R, V> copyOf(ObjDouble2ObjTable<R, V> source) {
        if (source instanceof ImmutableObjDouble2ObjTable<?, ?> immutable) {
            return (ObjDouble2ObjTable<R, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjDouble2ObjHashTable<R, V> copy = new ObjDouble2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjDouble2ObjTable<>(copy);
    }

    public static <R, V> ObjDouble2ObjTable<R, V> wrap(ObjDouble2ObjTable<R, V> target) {
        if (target instanceof ImmutableObjDouble2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjDouble2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(R row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(R row, double column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(R row, double column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(R row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(R row, double column, ObjDoubleFunction<? super R, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleObjConsumer<? super R, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjDouble2ObjTableCursor<R, V> cursor() {
        ObjDouble2ObjTableCursor<R, V> cursor = delegate.cursor();
        return new ObjDouble2ObjTableCursor<>() {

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
