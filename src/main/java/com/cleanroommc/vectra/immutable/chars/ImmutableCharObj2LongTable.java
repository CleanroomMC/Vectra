/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharObjLongConsumer;
import com.cleanroommc.vectra.api.function.CharObjToLongFunction;
import com.cleanroommc.vectra.api.table.chars.CharObj2LongTable;
import com.cleanroommc.vectra.api.table.chars.CharObj2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharObj2LongHashTable;

public final class ImmutableCharObj2LongTable<C> implements CharObj2LongTable<C>, Immutable {

    private static final CharObj2LongTable<?> EMPTY = new ImmutableCharObj2LongTable<>(new CharObj2LongHashTable<>());

    private final CharObj2LongTable<C> delegate;

    private ImmutableCharObj2LongTable(CharObj2LongTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2LongTable<C> of() {
        return (CharObj2LongTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2LongTable<C> copyOf(CharObj2LongTable<C> source) {
        if (source instanceof ImmutableCharObj2LongTable<?> immutable) {
            return (CharObj2LongTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharObj2LongHashTable<C> copy = new CharObj2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharObj2LongTable<>(copy);
    }

    public static <C> CharObj2LongTable<C> wrap(CharObj2LongTable<C> target) {
        if (target instanceof ImmutableCharObj2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharObj2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(char row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(char row, C column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(char row, C column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(char row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(char row, C column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(char row, C column, CharObjToLongFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjLongConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public CharObj2LongTableCursor<C> cursor() {
        CharObj2LongTableCursor<C> cursor = delegate.cursor();
        return new CharObj2LongTableCursor<>() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
