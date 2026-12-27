/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteDoubleFunction;
import com.cleanroommc.vectra.api.function.ByteDoubleObjConsumer;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2ObjTable;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteDouble2ObjHashTable;

public final class ImmutableByteDouble2ObjTable<V> implements ByteDouble2ObjTable<V>, Immutable {

    private static final ByteDouble2ObjTable<?> EMPTY = new ImmutableByteDouble2ObjTable<>(new ByteDouble2ObjHashTable<>());

    private final ByteDouble2ObjTable<V> delegate;

    private ImmutableByteDouble2ObjTable(ByteDouble2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteDouble2ObjTable<V> of() {
        return (ByteDouble2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ByteDouble2ObjTable<V> copyOf(ByteDouble2ObjTable<V> source) {
        if (source instanceof ImmutableByteDouble2ObjTable<?> immutable) {
            return (ByteDouble2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteDouble2ObjHashTable<V> copy = new ByteDouble2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteDouble2ObjTable<>(copy);
    }

    public static <V> ByteDouble2ObjTable<V> wrap(ByteDouble2ObjTable<V> target) {
        if (target instanceof ImmutableByteDouble2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteDouble2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(byte row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(byte row, double column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(byte row, double column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(byte row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(byte row, double column, ByteDoubleFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteDouble2ObjTableCursor<V> cursor() {
        ByteDouble2ObjTableCursor<V> cursor = delegate.cursor();
        return new ByteDouble2ObjTableCursor<>() {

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
