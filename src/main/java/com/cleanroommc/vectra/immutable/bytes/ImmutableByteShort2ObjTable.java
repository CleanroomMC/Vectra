/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortFunction;
import com.cleanroommc.vectra.api.function.ByteShortObjConsumer;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2ObjTable;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteShort2ObjHashTable;

public final class ImmutableByteShort2ObjTable<V> implements ByteShort2ObjTable<V>, Immutable {

    private static final ByteShort2ObjTable<?> EMPTY = new ImmutableByteShort2ObjTable<>(new ByteShort2ObjHashTable<>());

    private final ByteShort2ObjTable<V> delegate;

    private ImmutableByteShort2ObjTable(ByteShort2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteShort2ObjTable<V> of() {
        return (ByteShort2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteShort2ObjTable<V> copyOf(ByteShort2ObjTable<V> source) {
        if (source instanceof ImmutableByteShort2ObjTable<?> immutable) {
            return (ByteShort2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteShort2ObjHashTable<V> copy = new ByteShort2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteShort2ObjTable<>(copy);
    }

    public static <V> ByteShort2ObjTable<V> wrap(ByteShort2ObjTable<V> target) {
        if (target instanceof ImmutableByteShort2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteShort2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(byte row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(byte row, short column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(byte row, short column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte row, short column, ByteShortFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteShort2ObjTableCursor<V> cursor() {
        ByteShort2ObjTableCursor<V> cursor = delegate.cursor();
        return new ByteShort2ObjTableCursor<>() {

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
