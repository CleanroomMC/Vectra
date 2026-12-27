/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharFloatFunction;
import com.cleanroommc.vectra.api.function.CharFloatObjConsumer;
import com.cleanroommc.vectra.api.table.chars.CharFloat2ObjTable;
import com.cleanroommc.vectra.api.table.chars.CharFloat2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharFloat2ObjHashTable;

public final class ImmutableCharFloat2ObjTable<V> implements CharFloat2ObjTable<V>, Immutable {

    private static final CharFloat2ObjTable<?> EMPTY = new ImmutableCharFloat2ObjTable<>(new CharFloat2ObjHashTable<>());

    private final CharFloat2ObjTable<V> delegate;

    private ImmutableCharFloat2ObjTable(CharFloat2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharFloat2ObjTable<V> of() {
        return (CharFloat2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharFloat2ObjTable<V> copyOf(CharFloat2ObjTable<V> source) {
        if (source instanceof ImmutableCharFloat2ObjTable<?> immutable) {
            return (CharFloat2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharFloat2ObjHashTable<V> copy = new CharFloat2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharFloat2ObjTable<>(copy);
    }

    public static <V> CharFloat2ObjTable<V> wrap(CharFloat2ObjTable<V> target) {
        if (target instanceof ImmutableCharFloat2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharFloat2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(char row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(char row, float column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(char row, float column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(char row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(char row, float column, CharFloatFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharFloatObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public CharFloat2ObjTableCursor<V> cursor() {
        CharFloat2ObjTableCursor<V> cursor = delegate.cursor();
        return new CharFloat2ObjTableCursor<>() {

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
            public float column() {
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
