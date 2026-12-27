/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjShortConsumer;
import com.cleanroommc.vectra.api.function.IntObjToShortFunction;
import com.cleanroommc.vectra.api.table.ints.IntObj2ShortTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntObj2ShortHashTable;

public final class ImmutableIntObj2ShortTable<C> implements IntObj2ShortTable<C>, Immutable {

    private static final IntObj2ShortTable<?> EMPTY = new ImmutableIntObj2ShortTable<>(new IntObj2ShortHashTable<>());

    private final IntObj2ShortTable<C> delegate;

    private ImmutableIntObj2ShortTable(IntObj2ShortTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2ShortTable<C> of() {
        return (IntObj2ShortTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2ShortTable<C> copyOf(IntObj2ShortTable<C> source) {
        if (source instanceof ImmutableIntObj2ShortTable<?> immutable) {
            return (IntObj2ShortTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntObj2ShortHashTable<C> copy = new IntObj2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntObj2ShortTable<>(copy);
    }

    public static <C> IntObj2ShortTable<C> wrap(IntObj2ShortTable<C> target) {
        if (target instanceof ImmutableIntObj2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntObj2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(int row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(int row, C column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(int row, C column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(int row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(int row, C column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(int row, C column, IntObjToShortFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjShortConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public IntObj2ShortTableCursor<C> cursor() {
        IntObj2ShortTableCursor<C> cursor = delegate.cursor();
        return new IntObj2ShortTableCursor<>() {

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
