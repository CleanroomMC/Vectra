/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharObjFloatConsumer;
import com.cleanroommc.vectra.api.function.CharObjToFloatFunction;
import com.cleanroommc.vectra.api.table.chars.CharObj2FloatTable;
import com.cleanroommc.vectra.api.table.chars.CharObj2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharObj2FloatHashTable;

public final class ImmutableCharObj2FloatTable<C> implements CharObj2FloatTable<C>, Immutable {

    private static final CharObj2FloatTable<?> EMPTY = new ImmutableCharObj2FloatTable<>(new CharObj2FloatHashTable<>());

    private final CharObj2FloatTable<C> delegate;

    private ImmutableCharObj2FloatTable(CharObj2FloatTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2FloatTable<C> of() {
        return (CharObj2FloatTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2FloatTable<C> copyOf(CharObj2FloatTable<C> source) {
        if (source instanceof ImmutableCharObj2FloatTable<?> immutable) {
            return (CharObj2FloatTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharObj2FloatHashTable<C> copy = new CharObj2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharObj2FloatTable<>(copy);
    }

    public static <C> CharObj2FloatTable<C> wrap(CharObj2FloatTable<C> target) {
        if (target instanceof ImmutableCharObj2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharObj2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(char row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(char row, C column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(char row, C column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(char row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(char row, C column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(char row, C column, CharObjToFloatFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjFloatConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public CharObj2FloatTableCursor<C> cursor() {
        CharObj2FloatTableCursor<C> cursor = delegate.cursor();
        return new CharObj2FloatTableCursor<>() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
