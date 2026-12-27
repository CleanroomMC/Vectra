/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharObjFunction;
import com.cleanroommc.vectra.api.function.CharObjObjConsumer;
import com.cleanroommc.vectra.api.table.chars.CharObj2ObjTable;
import com.cleanroommc.vectra.api.table.chars.CharObj2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharObj2ObjHashTable;

public final class ImmutableCharObj2ObjTable<C, V> implements CharObj2ObjTable<C, V>, Immutable {

    private static final CharObj2ObjTable<?, ?> EMPTY = new ImmutableCharObj2ObjTable<>(new CharObj2ObjHashTable<>());

    private final CharObj2ObjTable<C, V> delegate;

    private ImmutableCharObj2ObjTable(CharObj2ObjTable<C, V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> CharObj2ObjTable<C, V> of() {
        return (CharObj2ObjTable<C, V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C, V> CharObj2ObjTable<C, V> copyOf(CharObj2ObjTable<C, V> source) {
        if (source instanceof ImmutableCharObj2ObjTable<?, ?> immutable) {
            return (CharObj2ObjTable<C, V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharObj2ObjHashTable<C, V> copy = new CharObj2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharObj2ObjTable<>(copy);
    }

    public static <C, V> CharObj2ObjTable<C, V> wrap(CharObj2ObjTable<C, V> target) {
        if (target instanceof ImmutableCharObj2ObjTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharObj2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(char row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(char row, C column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(char row, C column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(char row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(char row, C column, CharObjFunction<? super C, ? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjObjConsumer<? super C, ? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public CharObj2ObjTableCursor<C, V> cursor() {
        CharObj2ObjTableCursor<C, V> cursor = delegate.cursor();
        return new CharObj2ObjTableCursor<>() {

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
            public C column() {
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
