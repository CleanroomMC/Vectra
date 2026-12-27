/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleByteFunction;
import com.cleanroommc.vectra.api.function.DoubleByteObjConsumer;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2ObjTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleByte2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleByte2ObjHashTable;

public final class ImmutableDoubleByte2ObjTable<V> implements DoubleByte2ObjTable<V>, Immutable {

    private static final DoubleByte2ObjTable<?> EMPTY = new ImmutableDoubleByte2ObjTable<>(new DoubleByte2ObjHashTable<>());

    private final DoubleByte2ObjTable<V> delegate;

    private ImmutableDoubleByte2ObjTable(DoubleByte2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleByte2ObjTable<V> of() {
        return (DoubleByte2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> DoubleByte2ObjTable<V> copyOf(DoubleByte2ObjTable<V> source) {
        if (source instanceof ImmutableDoubleByte2ObjTable<?> immutable) {
            return (DoubleByte2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleByte2ObjHashTable<V> copy = new DoubleByte2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleByte2ObjTable<>(copy);
    }

    public static <V> DoubleByte2ObjTable<V> wrap(DoubleByte2ObjTable<V> target) {
        if (target instanceof ImmutableDoubleByte2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleByte2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(double row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(double row, byte column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(double row, byte column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(double row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(double row, byte column, DoubleByteFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleByteObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleByte2ObjTableCursor<V> cursor() {
        DoubleByte2ObjTableCursor<V> cursor = delegate.cursor();
        return new DoubleByte2ObjTableCursor<>() {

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
            public double row() {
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
