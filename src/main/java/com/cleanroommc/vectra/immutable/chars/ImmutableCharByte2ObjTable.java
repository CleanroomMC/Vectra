/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharByteFunction;
import com.cleanroommc.vectra.api.function.CharByteObjConsumer;
import com.cleanroommc.vectra.api.table.chars.CharByte2ObjTable;
import com.cleanroommc.vectra.api.table.chars.CharByte2ObjTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharByte2ObjHashTable;

public final class ImmutableCharByte2ObjTable<V> implements CharByte2ObjTable<V>, Immutable {

    private static final CharByte2ObjTable<?> EMPTY = new ImmutableCharByte2ObjTable<>(new CharByte2ObjHashTable<>());

    private final CharByte2ObjTable<V> delegate;

    private ImmutableCharByte2ObjTable(CharByte2ObjTable<V> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharByte2ObjTable<V> of() {
        return (CharByte2ObjTable<V>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <V> CharByte2ObjTable<V> copyOf(CharByte2ObjTable<V> source) {
        if (source instanceof ImmutableCharByte2ObjTable<?> immutable) {
            return (CharByte2ObjTable<V>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharByte2ObjHashTable<V> copy = new CharByte2ObjHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharByte2ObjTable<>(copy);
    }

    public static <V> CharByte2ObjTable<V> wrap(CharByte2ObjTable<V> target) {
        if (target instanceof ImmutableCharByte2ObjTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharByte2ObjTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public V get(char row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public V getOrDefault(char row, byte column, V fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public V put(char row, byte column, V value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V remove(char row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public V computeIfAbsent(char row, byte column, CharByteFunction<? extends V> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharByteObjConsumer<? super V> action) {
        delegate.forEach(action);
    }

    @Override
    public CharByte2ObjTableCursor<V> cursor() {
        CharByte2ObjTableCursor<V> cursor = delegate.cursor();
        return new CharByte2ObjTableCursor<>() {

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
