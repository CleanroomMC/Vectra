/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntObjToBooleanFunction;
import com.cleanroommc.vectra.api.table.ints.IntObj2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntObj2BooleanHashTable;

public final class ImmutableIntObj2BooleanTable<C> implements IntObj2BooleanTable<C>, Immutable {

    private static final IntObj2BooleanTable<?> EMPTY = new ImmutableIntObj2BooleanTable<>(new IntObj2BooleanHashTable<>());

    private final IntObj2BooleanTable<C> delegate;

    private ImmutableIntObj2BooleanTable(IntObj2BooleanTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2BooleanTable<C> of() {
        return (IntObj2BooleanTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2BooleanTable<C> copyOf(IntObj2BooleanTable<C> source) {
        if (source instanceof ImmutableIntObj2BooleanTable<?> immutable) {
            return (IntObj2BooleanTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntObj2BooleanHashTable<C> copy = new IntObj2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntObj2BooleanTable<>(copy);
    }

    public static <C> IntObj2BooleanTable<C> wrap(IntObj2BooleanTable<C> target) {
        if (target instanceof ImmutableIntObj2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntObj2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(int row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(int row, C column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(int row, C column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(int row, C column, IntObjToBooleanFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjBooleanConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public IntObj2BooleanTableCursor<C> cursor() {
        IntObj2BooleanTableCursor<C> cursor = delegate.cursor();
        return new IntObj2BooleanTableCursor<>() {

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
