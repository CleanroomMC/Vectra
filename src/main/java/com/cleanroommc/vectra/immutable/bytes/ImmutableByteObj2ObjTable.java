/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteObjFunction;
import com.cleanroommc.vectra.api.function.ByteObjObjConsumer;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2ObjTable;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteObj2ObjHashTable;

public final class ImmutableByteObj2ObjTable<C, V> implements ByteObj2ObjTable<C, V>, Immutable {

    private static final ByteObj2ObjTable<?, ?> EMPTY = new ImmutableByteObj2ObjTable<>(new ByteObj2ObjHashTable<>());

    private final ByteObj2ObjTable<C, V> delegate;

    private ImmutableByteObj2ObjTable(ByteObj2ObjTable<C, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> ByteObj2ObjTable<C, V> of() {
        return (ByteObj2ObjTable<C, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> ByteObj2ObjTable<C, V> copyOf(ByteObj2ObjTable<C, V> source) {
        if (source instanceof ImmutableByteObj2ObjTable<?, ?> immutable) {
            return (ByteObj2ObjTable<C, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteObj2ObjHashTable<C, V> copy = new ByteObj2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteObj2ObjTable<>(copy);
    }

    public static <C, V> ByteObj2ObjTable<C, V> wrap(ByteObj2ObjTable<C, V> target) {
        if (target instanceof ImmutableByteObj2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteObj2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(byte row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(byte row, C column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(byte row, C column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte row, C column, ByteObjFunction<? super C, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjObjConsumer<? super C, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteObj2ObjTableCursor<C, V> cursor() {
        ByteObj2ObjTableCursor<C, V> cursor = delegate.cursor();
        return new ByteObj2ObjTableCursor<>() {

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
            public C column() {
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
