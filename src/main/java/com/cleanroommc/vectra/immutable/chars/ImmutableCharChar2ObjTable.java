/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharCharFunction;
import com.cleanroommc.vectra.api.function.CharCharObjConsumer;
import com.cleanroommc.vectra.api.table.chars.CharChar2ObjTable;
import com.cleanroommc.vectra.api.table.chars.CharChar2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharChar2ObjHashTable;

public final class ImmutableCharChar2ObjTable<V> implements CharChar2ObjTable<V>, Immutable {

    private static final CharChar2ObjTable<?> EMPTY = new ImmutableCharChar2ObjTable<>(new CharChar2ObjHashTable<>());

    private final CharChar2ObjTable<V> delegate;

    private ImmutableCharChar2ObjTable(CharChar2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharChar2ObjTable<V> of() {
        return (CharChar2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharChar2ObjTable<V> copyOf(CharChar2ObjTable<V> source) {
        if (source instanceof ImmutableCharChar2ObjTable<?> immutable) {
            return (CharChar2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharChar2ObjHashTable<V> copy = new CharChar2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharChar2ObjTable<>(copy);
    }

    public static <V> CharChar2ObjTable<V> wrap(CharChar2ObjTable<V> target) {
        if (target instanceof ImmutableCharChar2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharChar2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(char row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(char row, char column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(char row, char column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(char row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(char row, char column, CharCharFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharCharObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public CharChar2ObjTableCursor<V> cursor() {
        CharChar2ObjTableCursor<V> cursor = delegate.cursor();
        return new CharChar2ObjTableCursor<>() {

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
