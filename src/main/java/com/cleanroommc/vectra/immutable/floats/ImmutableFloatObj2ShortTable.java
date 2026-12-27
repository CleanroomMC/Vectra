/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatObjShortConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToShortFunction;
import com.cleanroommc.vectra.api.table.floats.FloatObj2ShortTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatObj2ShortHashTable;

public final class ImmutableFloatObj2ShortTable<C> implements FloatObj2ShortTable<C>, Immutable {

    private static final FloatObj2ShortTable<?> EMPTY = new ImmutableFloatObj2ShortTable<>(new FloatObj2ShortHashTable<>());

    private final FloatObj2ShortTable<C> delegate;

    private ImmutableFloatObj2ShortTable(FloatObj2ShortTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2ShortTable<C> of() {
        return (FloatObj2ShortTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2ShortTable<C> copyOf(FloatObj2ShortTable<C> source) {
        if (source instanceof ImmutableFloatObj2ShortTable<?> immutable) {
            return (FloatObj2ShortTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatObj2ShortHashTable<C> copy = new FloatObj2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatObj2ShortTable<>(copy);
    }

    public static <C> FloatObj2ShortTable<C> wrap(FloatObj2ShortTable<C> target) {
        if (target instanceof ImmutableFloatObj2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatObj2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(float row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(float row, C column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(float row, C column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(float row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(float row, C column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(float row, C column, FloatObjToShortFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjShortConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatObj2ShortTableCursor<C> cursor() {
        FloatObj2ShortTableCursor<C> cursor = delegate.cursor();
        return new FloatObj2ShortTableCursor<>() {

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
            public float row() {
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
