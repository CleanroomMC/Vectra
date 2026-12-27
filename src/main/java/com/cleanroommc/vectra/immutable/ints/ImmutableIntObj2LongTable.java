/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjLongConsumer;
import com.cleanroommc.vectra.api.function.IntObjToLongFunction;
import com.cleanroommc.vectra.api.table.ints.IntObj2LongTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntObj2LongHashTable;

public final class ImmutableIntObj2LongTable<C> implements IntObj2LongTable<C>, Immutable {

    private static final IntObj2LongTable<?> EMPTY = new ImmutableIntObj2LongTable<>(new IntObj2LongHashTable<>());

    private final IntObj2LongTable<C> delegate;

    private ImmutableIntObj2LongTable(IntObj2LongTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2LongTable<C> of() {
        return (IntObj2LongTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2LongTable<C> copyOf(IntObj2LongTable<C> source) {
        if (source instanceof ImmutableIntObj2LongTable<?> immutable) {
            return (IntObj2LongTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntObj2LongHashTable<C> copy = new IntObj2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntObj2LongTable<>(copy);
    }

    public static <C> IntObj2LongTable<C> wrap(IntObj2LongTable<C> target) {
        if (target instanceof ImmutableIntObj2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntObj2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(int row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(int row, C column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(int row, C column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(int row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(int row, C column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(int row, C column, IntObjToLongFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjLongConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public IntObj2LongTableCursor<C> cursor() {
        IntObj2LongTableCursor<C> cursor = delegate.cursor();
        return new IntObj2LongTableCursor<>() {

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
