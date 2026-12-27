/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjIntConsumer;
import com.cleanroommc.vectra.api.function.IntObjToIntFunction;
import com.cleanroommc.vectra.api.table.ints.IntObj2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntObj2IntHashTable;

public final class ImmutableIntObj2IntTable<C> implements IntObj2IntTable<C>, Immutable {

    private static final IntObj2IntTable<?> EMPTY = new ImmutableIntObj2IntTable<>(new IntObj2IntHashTable<>());

    private final IntObj2IntTable<C> delegate;

    private ImmutableIntObj2IntTable(IntObj2IntTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2IntTable<C> of() {
        return (IntObj2IntTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2IntTable<C> copyOf(IntObj2IntTable<C> source) {
        if (source instanceof ImmutableIntObj2IntTable<?> immutable) {
            return (IntObj2IntTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntObj2IntHashTable<C> copy = new IntObj2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntObj2IntTable<>(copy);
    }

    public static <C> IntObj2IntTable<C> wrap(IntObj2IntTable<C> target) {
        if (target instanceof ImmutableIntObj2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntObj2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(int row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(int row, C column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(int row, C column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(int row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(int row, C column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(int row, C column, IntObjToIntFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjIntConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public IntObj2IntTableCursor<C> cursor() {
        IntObj2IntTableCursor<C> cursor = delegate.cursor();
        return new IntObj2IntTableCursor<>() {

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
