/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharObjCharConsumer;
import com.cleanroommc.vectra.api.function.CharObjToCharFunction;
import com.cleanroommc.vectra.api.table.chars.CharObj2CharTable;
import com.cleanroommc.vectra.api.table.chars.CharObj2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharObj2CharHashTable;

public final class ImmutableCharObj2CharTable<C> implements CharObj2CharTable<C>, Immutable {

    private static final CharObj2CharTable<?> EMPTY = new ImmutableCharObj2CharTable<>(new CharObj2CharHashTable<>());

    private final CharObj2CharTable<C> delegate;

    private ImmutableCharObj2CharTable(CharObj2CharTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2CharTable<C> of() {
        return (CharObj2CharTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2CharTable<C> copyOf(CharObj2CharTable<C> source) {
        if (source instanceof ImmutableCharObj2CharTable<?> immutable) {
            return (CharObj2CharTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharObj2CharHashTable<C> copy = new CharObj2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharObj2CharTable<>(copy);
    }

    public static <C> CharObj2CharTable<C> wrap(CharObj2CharTable<C> target) {
        if (target instanceof ImmutableCharObj2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharObj2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(char row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(char row, C column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(char row, C column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(char row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(char row, C column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(char row, C column, CharObjToCharFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjCharConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public CharObj2CharTableCursor<C> cursor() {
        CharObj2CharTableCursor<C> cursor = delegate.cursor();
        return new CharObj2CharTableCursor<>() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
