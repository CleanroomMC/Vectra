/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortByteFunction;
import com.cleanroommc.vectra.api.function.ShortByteObjConsumer;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2ObjTable;
import com.cleanroommc.vectra.api.table.shorts.ShortByte2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortByte2ObjHashTable;

public final class ImmutableShortByte2ObjTable<V> implements ShortByte2ObjTable<V>, Immutable {

    private static final ShortByte2ObjTable<?> EMPTY = new ImmutableShortByte2ObjTable<>(new ShortByte2ObjHashTable<>());

    private final ShortByte2ObjTable<V> delegate;

    private ImmutableShortByte2ObjTable(ShortByte2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortByte2ObjTable<V> of() {
        return (ShortByte2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> ShortByte2ObjTable<V> copyOf(ShortByte2ObjTable<V> source) {
        if (source instanceof ImmutableShortByte2ObjTable<?> immutable) {
            return (ShortByte2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortByte2ObjHashTable<V> copy = new ShortByte2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortByte2ObjTable<>(copy);
    }

    public static <V> ShortByte2ObjTable<V> wrap(ShortByte2ObjTable<V> target) {
        if (target instanceof ImmutableShortByte2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortByte2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(short row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(short row, byte column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(short row, byte column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(short row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(short row, byte column, ShortByteFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortByteObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortByte2ObjTableCursor<V> cursor() {
        ShortByte2ObjTableCursor<V> cursor = delegate.cursor();
        return new ShortByte2ObjTableCursor<>() {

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
            public short row() {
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
