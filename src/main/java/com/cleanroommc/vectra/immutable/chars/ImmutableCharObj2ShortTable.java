/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharObjShortConsumer;
import com.cleanroommc.vectra.api.function.CharObjToShortFunction;
import com.cleanroommc.vectra.api.table.chars.CharObj2ShortTable;
import com.cleanroommc.vectra.api.table.chars.CharObj2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharObj2ShortHashTable;

public final class ImmutableCharObj2ShortTable<C> implements CharObj2ShortTable<C>, Immutable {

    private static final CharObj2ShortTable<?> EMPTY = new ImmutableCharObj2ShortTable<>(new CharObj2ShortHashTable<>());

    private final CharObj2ShortTable<C> delegate;

    private ImmutableCharObj2ShortTable(CharObj2ShortTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2ShortTable<C> of() {
        return (CharObj2ShortTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2ShortTable<C> copyOf(CharObj2ShortTable<C> source) {
        if (source instanceof ImmutableCharObj2ShortTable<?> immutable) {
            return (CharObj2ShortTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharObj2ShortHashTable<C> copy = new CharObj2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharObj2ShortTable<>(copy);
    }

    public static <C> CharObj2ShortTable<C> wrap(CharObj2ShortTable<C> target) {
        if (target instanceof ImmutableCharObj2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharObj2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(char row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(char row, C column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(char row, C column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(char row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(char row, C column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(char row, C column, CharObjToShortFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjShortConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public CharObj2ShortTableCursor<C> cursor() {
        CharObj2ShortTableCursor<C> cursor = delegate.cursor();
        return new CharObj2ShortTableCursor<>() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
