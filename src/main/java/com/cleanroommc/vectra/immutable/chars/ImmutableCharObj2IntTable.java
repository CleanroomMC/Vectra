/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharObjIntConsumer;
import com.cleanroommc.vectra.api.function.CharObjToIntFunction;
import com.cleanroommc.vectra.api.table.chars.CharObj2IntTable;
import com.cleanroommc.vectra.api.table.chars.CharObj2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharObj2IntHashTable;

public final class ImmutableCharObj2IntTable<C> implements CharObj2IntTable<C>, Immutable {

    private static final CharObj2IntTable<?> EMPTY = new ImmutableCharObj2IntTable<>(new CharObj2IntHashTable<>());

    private final CharObj2IntTable<C> delegate;

    private ImmutableCharObj2IntTable(CharObj2IntTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2IntTable<C> of() {
        return (CharObj2IntTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2IntTable<C> copyOf(CharObj2IntTable<C> source) {
        if (source instanceof ImmutableCharObj2IntTable<?> immutable) {
            return (CharObj2IntTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharObj2IntHashTable<C> copy = new CharObj2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharObj2IntTable<>(copy);
    }

    public static <C> CharObj2IntTable<C> wrap(CharObj2IntTable<C> target) {
        if (target instanceof ImmutableCharObj2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharObj2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(char row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(char row, C column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(char row, C column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(char row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(char row, C column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(char row, C column, CharObjToIntFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjIntConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public CharObj2IntTableCursor<C> cursor() {
        CharObj2IntTableCursor<C> cursor = delegate.cursor();
        return new CharObj2IntTableCursor<>() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
