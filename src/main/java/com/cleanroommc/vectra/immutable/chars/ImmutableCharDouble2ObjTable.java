/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharDoubleFunction;
import com.cleanroommc.vectra.api.function.CharDoubleObjConsumer;
import com.cleanroommc.vectra.api.table.chars.CharDouble2ObjTable;
import com.cleanroommc.vectra.api.table.chars.CharDouble2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharDouble2ObjHashTable;

public final class ImmutableCharDouble2ObjTable<V> implements CharDouble2ObjTable<V>, Immutable {

    private static final CharDouble2ObjTable<?> EMPTY = new ImmutableCharDouble2ObjTable<>(new CharDouble2ObjHashTable<>());

    private final CharDouble2ObjTable<V> delegate;

    private ImmutableCharDouble2ObjTable(CharDouble2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharDouble2ObjTable<V> of() {
        return (CharDouble2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharDouble2ObjTable<V> copyOf(CharDouble2ObjTable<V> source) {
        if (source instanceof ImmutableCharDouble2ObjTable<?> immutable) {
            return (CharDouble2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharDouble2ObjHashTable<V> copy = new CharDouble2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharDouble2ObjTable<>(copy);
    }

    public static <V> CharDouble2ObjTable<V> wrap(CharDouble2ObjTable<V> target) {
        if (target instanceof ImmutableCharDouble2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharDouble2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(char row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(char row, double column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(char row, double column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(char row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(char row, double column, CharDoubleFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharDoubleObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public CharDouble2ObjTableCursor<V> cursor() {
        CharDouble2ObjTableCursor<V> cursor = delegate.cursor();
        return new CharDouble2ObjTableCursor<>() {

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
            public char row() {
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
