/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntByteFunction;
import com.cleanroommc.vectra.api.function.IntByteObjConsumer;
import com.cleanroommc.vectra.api.table.ints.IntByte2ObjTable;
import com.cleanroommc.vectra.api.table.ints.IntByte2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntByte2ObjHashTable;

public final class ImmutableIntByte2ObjTable<V> implements IntByte2ObjTable<V>, Immutable {

    private static final IntByte2ObjTable<?> EMPTY = new ImmutableIntByte2ObjTable<>(new IntByte2ObjHashTable<>());

    private final IntByte2ObjTable<V> delegate;

    private ImmutableIntByte2ObjTable(IntByte2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntByte2ObjTable<V> of() {
        return (IntByte2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> IntByte2ObjTable<V> copyOf(IntByte2ObjTable<V> source) {
        if (source instanceof ImmutableIntByte2ObjTable<?> immutable) {
            return (IntByte2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntByte2ObjHashTable<V> copy = new IntByte2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntByte2ObjTable<>(copy);
    }

    public static <V> IntByte2ObjTable<V> wrap(IntByte2ObjTable<V> target) {
        if (target instanceof ImmutableIntByte2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntByte2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(int row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(int row, byte column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(int row, byte column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(int row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(int row, byte column, IntByteFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public IntByte2ObjTableCursor<V> cursor() {
        IntByte2ObjTableCursor<V> cursor = delegate.cursor();
        return new IntByte2ObjTableCursor<>() {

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
            public int row() {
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
