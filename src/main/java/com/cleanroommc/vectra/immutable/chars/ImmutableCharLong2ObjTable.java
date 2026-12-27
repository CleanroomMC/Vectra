/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharLongFunction;
import com.cleanroommc.vectra.api.function.CharLongObjConsumer;
import com.cleanroommc.vectra.api.table.chars.CharLong2ObjTable;
import com.cleanroommc.vectra.api.table.chars.CharLong2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharLong2ObjHashTable;

public final class ImmutableCharLong2ObjTable<V> implements CharLong2ObjTable<V>, Immutable {

    private static final CharLong2ObjTable<?> EMPTY = new ImmutableCharLong2ObjTable<>(new CharLong2ObjHashTable<>());

    private final CharLong2ObjTable<V> delegate;

    private ImmutableCharLong2ObjTable(CharLong2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharLong2ObjTable<V> of() {
        return (CharLong2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharLong2ObjTable<V> copyOf(CharLong2ObjTable<V> source) {
        if (source instanceof ImmutableCharLong2ObjTable<?> immutable) {
            return (CharLong2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharLong2ObjHashTable<V> copy = new CharLong2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharLong2ObjTable<>(copy);
    }

    public static <V> CharLong2ObjTable<V> wrap(CharLong2ObjTable<V> target) {
        if (target instanceof ImmutableCharLong2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharLong2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(char row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(char row, long column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(char row, long column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(char row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(char row, long column, CharLongFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharLongObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public CharLong2ObjTableCursor<V> cursor() {
        CharLong2ObjTableCursor<V> cursor = delegate.cursor();
        return new CharLong2ObjTableCursor<>() {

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
            public long column() {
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
