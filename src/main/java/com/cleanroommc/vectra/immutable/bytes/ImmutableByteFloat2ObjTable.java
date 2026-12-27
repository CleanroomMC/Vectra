/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatFunction;
import com.cleanroommc.vectra.api.function.ByteFloatObjConsumer;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2ObjTable;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteFloat2ObjHashTable;

public final class ImmutableByteFloat2ObjTable<V> implements ByteFloat2ObjTable<V>, Immutable {

    private static final ByteFloat2ObjTable<?> EMPTY = new ImmutableByteFloat2ObjTable<>(new ByteFloat2ObjHashTable<>());

    private final ByteFloat2ObjTable<V> delegate;

    private ImmutableByteFloat2ObjTable(ByteFloat2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteFloat2ObjTable<V> of() {
        return (ByteFloat2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteFloat2ObjTable<V> copyOf(ByteFloat2ObjTable<V> source) {
        if (source instanceof ImmutableByteFloat2ObjTable<?> immutable) {
            return (ByteFloat2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteFloat2ObjHashTable<V> copy = new ByteFloat2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteFloat2ObjTable<>(copy);
    }

    public static <V> ByteFloat2ObjTable<V> wrap(ByteFloat2ObjTable<V> target) {
        if (target instanceof ImmutableByteFloat2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteFloat2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(byte row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(byte row, float column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(byte row, float column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte row, float column, ByteFloatFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteFloat2ObjTableCursor<V> cursor() {
        ByteFloat2ObjTableCursor<V> cursor = delegate.cursor();
        return new ByteFloat2ObjTableCursor<>() {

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
            public byte row() {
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
