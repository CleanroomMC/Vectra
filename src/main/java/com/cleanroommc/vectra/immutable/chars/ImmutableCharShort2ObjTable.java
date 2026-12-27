/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharShortFunction;
import com.cleanroommc.vectra.api.function.CharShortObjConsumer;
import com.cleanroommc.vectra.api.table.chars.CharShort2ObjTable;
import com.cleanroommc.vectra.api.table.chars.CharShort2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharShort2ObjHashTable;

public final class ImmutableCharShort2ObjTable<V> implements CharShort2ObjTable<V>, Immutable {

    private static final CharShort2ObjTable<?> EMPTY = new ImmutableCharShort2ObjTable<>(new CharShort2ObjHashTable<>());

    private final CharShort2ObjTable<V> delegate;

    private ImmutableCharShort2ObjTable(CharShort2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharShort2ObjTable<V> of() {
        return (CharShort2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharShort2ObjTable<V> copyOf(CharShort2ObjTable<V> source) {
        if (source instanceof ImmutableCharShort2ObjTable<?> immutable) {
            return (CharShort2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharShort2ObjHashTable<V> copy = new CharShort2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharShort2ObjTable<>(copy);
    }

    public static <V> CharShort2ObjTable<V> wrap(CharShort2ObjTable<V> target) {
        if (target instanceof ImmutableCharShort2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharShort2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(char row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(char row, short column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(char row, short column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(char row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(char row, short column, CharShortFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharShortObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public CharShort2ObjTableCursor<V> cursor() {
        CharShort2ObjTableCursor<V> cursor = delegate.cursor();
        return new CharShort2ObjTableCursor<>() {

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
            public short column() {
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
