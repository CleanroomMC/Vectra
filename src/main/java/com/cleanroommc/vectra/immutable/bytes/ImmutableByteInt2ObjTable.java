/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntFunction;
import com.cleanroommc.vectra.api.function.ByteIntObjConsumer;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2ObjTable;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteInt2ObjHashTable;

public final class ImmutableByteInt2ObjTable<V> implements ByteInt2ObjTable<V>, Immutable {

    private static final ByteInt2ObjTable<?> EMPTY = new ImmutableByteInt2ObjTable<>(new ByteInt2ObjHashTable<>());

    private final ByteInt2ObjTable<V> delegate;

    private ImmutableByteInt2ObjTable(ByteInt2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteInt2ObjTable<V> of() {
        return (ByteInt2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteInt2ObjTable<V> copyOf(ByteInt2ObjTable<V> source) {
        if (source instanceof ImmutableByteInt2ObjTable<?> immutable) {
            return (ByteInt2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteInt2ObjHashTable<V> copy = new ByteInt2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteInt2ObjTable<>(copy);
    }

    public static <V> ByteInt2ObjTable<V> wrap(ByteInt2ObjTable<V> target) {
        if (target instanceof ImmutableByteInt2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteInt2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(byte row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(byte row, int column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(byte row, int column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte row, int column, ByteIntFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteInt2ObjTableCursor<V> cursor() {
        ByteInt2ObjTableCursor<V> cursor = delegate.cursor();
        return new ByteInt2ObjTableCursor<>() {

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
