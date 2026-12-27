/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteLongFunction;
import com.cleanroommc.vectra.api.function.ByteLongObjConsumer;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2ObjTable;
import com.cleanroommc.vectra.api.table.bytes.ByteLong2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteLong2ObjHashTable;

public final class ImmutableByteLong2ObjTable<V> implements ByteLong2ObjTable<V>, Immutable {

    private static final ByteLong2ObjTable<?> EMPTY = new ImmutableByteLong2ObjTable<>(new ByteLong2ObjHashTable<>());

    private final ByteLong2ObjTable<V> delegate;

    private ImmutableByteLong2ObjTable(ByteLong2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteLong2ObjTable<V> of() {
        return (ByteLong2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteLong2ObjTable<V> copyOf(ByteLong2ObjTable<V> source) {
        if (source instanceof ImmutableByteLong2ObjTable<?> immutable) {
            return (ByteLong2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteLong2ObjHashTable<V> copy = new ByteLong2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteLong2ObjTable<>(copy);
    }

    public static <V> ByteLong2ObjTable<V> wrap(ByteLong2ObjTable<V> target) {
        if (target instanceof ImmutableByteLong2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteLong2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(byte row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(byte row, long column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(byte row, long column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte row, long column, ByteLongFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteLongObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteLong2ObjTableCursor<V> cursor() {
        ByteLong2ObjTableCursor<V> cursor = delegate.cursor();
        return new ByteLong2ObjTableCursor<>() {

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
