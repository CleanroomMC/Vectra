/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteByteFunction;
import com.cleanroommc.vectra.api.function.ByteByteObjConsumer;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2ObjTable;
import com.cleanroommc.vectra.api.table.bytes.ByteByte2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteByte2ObjHashTable;

public final class ImmutableByteByte2ObjTable<V> implements ByteByte2ObjTable<V>, Immutable {

    private static final ByteByte2ObjTable<?> EMPTY = new ImmutableByteByte2ObjTable<>(new ByteByte2ObjHashTable<>());

    private final ByteByte2ObjTable<V> delegate;

    private ImmutableByteByte2ObjTable(ByteByte2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteByte2ObjTable<V> of() {
        return (ByteByte2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteByte2ObjTable<V> copyOf(ByteByte2ObjTable<V> source) {
        if (source instanceof ImmutableByteByte2ObjTable<?> immutable) {
            return (ByteByte2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteByte2ObjHashTable<V> copy = new ByteByte2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteByte2ObjTable<>(copy);
    }

    public static <V> ByteByte2ObjTable<V> wrap(ByteByte2ObjTable<V> target) {
        if (target instanceof ImmutableByteByte2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteByte2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(byte row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(byte row, byte column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(byte row, byte column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte row, byte column, ByteByteFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteByteObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteByte2ObjTableCursor<V> cursor() {
        ByteByte2ObjTableCursor<V> cursor = delegate.cursor();
        return new ByteByte2ObjTableCursor<>() {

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
