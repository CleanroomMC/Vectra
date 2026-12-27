/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjByteFunction;
import com.cleanroommc.vectra.api.function.ObjByteObjConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjByte2ObjTable;
import com.cleanroommc.vectra.api.table.objs.ObjByte2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjByte2ObjHashTable;

public final class ImmutableObjByte2ObjTable<R, V> implements ObjByte2ObjTable<R, V>, Immutable {

    private static final ObjByte2ObjTable<?, ?> EMPTY = new ImmutableObjByte2ObjTable<>(new ObjByte2ObjHashTable<>());

    private final ObjByte2ObjTable<R, V> delegate;

    private ImmutableObjByte2ObjTable(ObjByte2ObjTable<R, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjByte2ObjTable<R, V> of() {
        return (ObjByte2ObjTable<R, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, V> ObjByte2ObjTable<R, V> copyOf(ObjByte2ObjTable<R, V> source) {
        if (source instanceof ImmutableObjByte2ObjTable<?, ?> immutable) {
            return (ObjByte2ObjTable<R, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjByte2ObjHashTable<R, V> copy = new ObjByte2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjByte2ObjTable<>(copy);
    }

    public static <R, V> ObjByte2ObjTable<R, V> wrap(ObjByte2ObjTable<R, V> target) {
        if (target instanceof ImmutableObjByte2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjByte2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(R row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(R row, byte column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(R row, byte column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(R row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(R row, byte column, ObjByteFunction<? super R, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteObjConsumer<? super R, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjByte2ObjTableCursor<R, V> cursor() {
        ObjByte2ObjTableCursor<R, V> cursor = delegate.cursor();
        return new ObjByte2ObjTableCursor<>() {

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
            public byte column() {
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
