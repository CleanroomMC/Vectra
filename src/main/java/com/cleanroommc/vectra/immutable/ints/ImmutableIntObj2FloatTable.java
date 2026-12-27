/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntObjFloatConsumer;
import com.cleanroommc.vectra.api.function.IntObjToFloatFunction;
import com.cleanroommc.vectra.api.table.ints.IntObj2FloatTable;
import com.cleanroommc.vectra.api.table.ints.IntObj2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntObj2FloatHashTable;

public final class ImmutableIntObj2FloatTable<C> implements IntObj2FloatTable<C>, Immutable {

    private static final IntObj2FloatTable<?> EMPTY = new ImmutableIntObj2FloatTable<>(new IntObj2FloatHashTable<>());

    private final IntObj2FloatTable<C> delegate;

    private ImmutableIntObj2FloatTable(IntObj2FloatTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2FloatTable<C> of() {
        return (IntObj2FloatTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> IntObj2FloatTable<C> copyOf(IntObj2FloatTable<C> source) {
        if (source instanceof ImmutableIntObj2FloatTable<?> immutable) {
            return (IntObj2FloatTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntObj2FloatHashTable<C> copy = new IntObj2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableIntObj2FloatTable<>(copy);
    }

    public static <C> IntObj2FloatTable<C> wrap(IntObj2FloatTable<C> target) {
        if (target instanceof ImmutableIntObj2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntObj2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(int row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(int row, C column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(int row, C column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(int row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(int row, C column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(int row, C column, IntObjToFloatFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntObjFloatConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public IntObj2FloatTableCursor<C> cursor() {
        IntObj2FloatTableCursor<C> cursor = delegate.cursor();
        return new IntObj2FloatTableCursor<>() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
