/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharIntFunction;
import com.cleanroommc.vectra.api.function.CharIntObjConsumer;
import com.cleanroommc.vectra.api.table.chars.CharInt2ObjTable;
import com.cleanroommc.vectra.api.table.chars.CharInt2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharInt2ObjHashTable;

public final class ImmutableCharInt2ObjTable<V> implements CharInt2ObjTable<V>, Immutable {

    private static final CharInt2ObjTable<?> EMPTY = new ImmutableCharInt2ObjTable<>(new CharInt2ObjHashTable<>());

    private final CharInt2ObjTable<V> delegate;

    private ImmutableCharInt2ObjTable(CharInt2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharInt2ObjTable<V> of() {
        return (CharInt2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharInt2ObjTable<V> copyOf(CharInt2ObjTable<V> source) {
        if (source instanceof ImmutableCharInt2ObjTable<?> immutable) {
            return (CharInt2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharInt2ObjHashTable<V> copy = new CharInt2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharInt2ObjTable<>(copy);
    }

    public static <V> CharInt2ObjTable<V> wrap(CharInt2ObjTable<V> target) {
        if (target instanceof ImmutableCharInt2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharInt2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(char row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(char row, int column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(char row, int column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(char row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(char row, int column, CharIntFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharIntObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public CharInt2ObjTableCursor<V> cursor() {
        CharInt2ObjTableCursor<V> cursor = delegate.cursor();
        return new CharInt2ObjTableCursor<>() {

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
            public int column() {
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
