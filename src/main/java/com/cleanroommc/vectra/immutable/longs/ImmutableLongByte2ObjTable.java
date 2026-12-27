/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongByteFunction;
import com.cleanroommc.vectra.api.function.LongByteObjConsumer;
import com.cleanroommc.vectra.api.table.longs.LongByte2ObjTable;
import com.cleanroommc.vectra.api.table.longs.LongByte2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongByte2ObjHashTable;

public final class ImmutableLongByte2ObjTable<V> implements LongByte2ObjTable<V>, Immutable {

    private static final LongByte2ObjTable<?> EMPTY = new ImmutableLongByte2ObjTable<>(new LongByte2ObjHashTable<>());

    private final LongByte2ObjTable<V> delegate;

    private ImmutableLongByte2ObjTable(LongByte2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongByte2ObjTable<V> of() {
        return (LongByte2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> LongByte2ObjTable<V> copyOf(LongByte2ObjTable<V> source) {
        if (source instanceof ImmutableLongByte2ObjTable<?> immutable) {
            return (LongByte2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongByte2ObjHashTable<V> copy = new LongByte2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongByte2ObjTable<>(copy);
    }

    public static <V> LongByte2ObjTable<V> wrap(LongByte2ObjTable<V> target) {
        if (target instanceof ImmutableLongByte2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongByte2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(long row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(long row, byte column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(long row, byte column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(long row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(long row, byte column, LongByteFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongByteObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public LongByte2ObjTableCursor<V> cursor() {
        LongByte2ObjTableCursor<V> cursor = delegate.cursor();
        return new LongByte2ObjTableCursor<>() {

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
            public long row() {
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
