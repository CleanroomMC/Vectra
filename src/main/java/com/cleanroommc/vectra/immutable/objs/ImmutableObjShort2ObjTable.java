/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortFunction;
import com.cleanroommc.vectra.api.function.ObjShortObjConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjShort2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjShort2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjShort2ObjHashTable;

public final class ImmutableObjShort2ObjTable<R, V> implements ObjShort2ObjTable<R, V>, Immutable {

    private static final ObjShort2ObjTable<?, ?> EMPTY = new ImmutableObjShort2ObjTable<>(new ObjShort2ObjHashTable<>());

    private final ObjShort2ObjTable<R, V> delegate;

    private ImmutableObjShort2ObjTable(ObjShort2ObjTable<R, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjShort2ObjTable<R, V> of() {
        return (ObjShort2ObjTable<R, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjShort2ObjTable<R, V> copyOf(ObjShort2ObjTable<R, V> source) {
        if (source instanceof ImmutableObjShort2ObjTable<?, ?> immutable) {
            return (ObjShort2ObjTable<R, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjShort2ObjHashTable<R, V> copy = new ObjShort2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjShort2ObjTable<>(copy);
    }

    public static <R, V> ObjShort2ObjTable<R, V> wrap(ObjShort2ObjTable<R, V> target) {
        if (target instanceof ImmutableObjShort2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjShort2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(R row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(R row, short column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(R row, short column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(R row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(R row, short column, ObjShortFunction<? super R, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortObjConsumer<? super R, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjShort2ObjTableCursor<R, V> cursor() {
        ObjShort2ObjTableCursor<R, V> cursor = delegate.cursor();
        return new ObjShort2ObjTableCursor<>() {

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
            public short column() {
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
