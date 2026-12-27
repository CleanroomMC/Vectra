/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjCharConsumer;
import com.cleanroommc.vectra.api.function.IntObjToCharFunction;
import com.cleanroommc.vectra.api.table.ints.IntObj2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntObj2CharHashTable;

public final class ImmutableIntObj2CharTable<C> implements IntObj2CharTable<C>, Immutable {

    private static final IntObj2CharTable<?> EMPTY = new ImmutableIntObj2CharTable<>(new IntObj2CharHashTable<>());

    private final IntObj2CharTable<C> delegate;

    private ImmutableIntObj2CharTable(IntObj2CharTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2CharTable<C> of() {
        return (IntObj2CharTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2CharTable<C> copyOf(IntObj2CharTable<C> source) {
        if (source instanceof ImmutableIntObj2CharTable<?> immutable) {
            return (IntObj2CharTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntObj2CharHashTable<C> copy = new IntObj2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntObj2CharTable<>(copy);
    }

    public static <C> IntObj2CharTable<C> wrap(IntObj2CharTable<C> target) {
        if (target instanceof ImmutableIntObj2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntObj2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(int row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(int row, C column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(int row, C column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(int row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(int row, C column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(int row, C column, IntObjToCharFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjCharConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public IntObj2CharTableCursor<C> cursor() {
        IntObj2CharTableCursor<C> cursor = delegate.cursor();
        return new IntObj2CharTableCursor<>() {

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
            public int row() {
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
