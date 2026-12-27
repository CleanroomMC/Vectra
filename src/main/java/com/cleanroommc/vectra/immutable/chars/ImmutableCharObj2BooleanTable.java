/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.chars;

import com.cleanroommc.vectra.api.function.CharObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.CharObjToBooleanFunction;
import com.cleanroommc.vectra.api.table.chars.CharObj2BooleanTable;
import com.cleanroommc.vectra.api.table.chars.CharObj2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.chars.CharObj2BooleanHashTable;

public final class ImmutableCharObj2BooleanTable<C> implements CharObj2BooleanTable<C>, Immutable {

    private static final CharObj2BooleanTable<?> EMPTY = new ImmutableCharObj2BooleanTable<>(new CharObj2BooleanHashTable<>());

    private final CharObj2BooleanTable<C> delegate;

    private ImmutableCharObj2BooleanTable(CharObj2BooleanTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2BooleanTable<C> of() {
        return (CharObj2BooleanTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> CharObj2BooleanTable<C> copyOf(CharObj2BooleanTable<C> source) {
        if (source instanceof ImmutableCharObj2BooleanTable<?> immutable) {
            return (CharObj2BooleanTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        CharObj2BooleanHashTable<C> copy = new CharObj2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableCharObj2BooleanTable<>(copy);
    }

    public static <C> CharObj2BooleanTable<C> wrap(CharObj2BooleanTable<C> target) {
        if (target instanceof ImmutableCharObj2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableCharObj2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(char row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(char row, C column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(char row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(char row, C column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(char row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(char row, C column, CharObjToBooleanFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(CharObjBooleanConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public CharObj2BooleanTableCursor<C> cursor() {
        CharObj2BooleanTableCursor<C> cursor = delegate.cursor();
        return new CharObj2BooleanTableCursor<>() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
