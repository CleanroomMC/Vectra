/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteCharFunction;
import com.cleanroommc.vectra.api.function.ByteCharObjConsumer;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2ObjTable;
import com.cleanroommc.vectra.api.table.bytes.ByteChar2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteChar2ObjHashTable;

public final class ImmutableByteChar2ObjTable<V> implements ByteChar2ObjTable<V>, Immutable {

    private static final ByteChar2ObjTable<?> EMPTY = new ImmutableByteChar2ObjTable<>(new ByteChar2ObjHashTable<>());

    private final ByteChar2ObjTable<V> delegate;

    private ImmutableByteChar2ObjTable(ByteChar2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteChar2ObjTable<V> of() {
        return (ByteChar2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteChar2ObjTable<V> copyOf(ByteChar2ObjTable<V> source) {
        if (source instanceof ImmutableByteChar2ObjTable<?> immutable) {
            return (ByteChar2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteChar2ObjHashTable<V> copy = new ByteChar2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteChar2ObjTable<>(copy);
    }

    public static <V> ByteChar2ObjTable<V> wrap(ByteChar2ObjTable<V> target) {
        if (target instanceof ImmutableByteChar2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteChar2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(byte row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(byte row, char column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(byte row, char column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte row, char column, ByteCharFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteCharObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteChar2ObjTableCursor<V> cursor() {
        ByteChar2ObjTableCursor<V> cursor = delegate.cursor();
        return new ByteChar2ObjTableCursor<>() {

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
