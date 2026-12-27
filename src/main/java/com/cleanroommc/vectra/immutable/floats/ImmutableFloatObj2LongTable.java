/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatObjLongConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToLongFunction;
import com.cleanroommc.vectra.api.table.floats.FloatObj2LongTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatObj2LongHashTable;

public final class ImmutableFloatObj2LongTable<C> implements FloatObj2LongTable<C>, Immutable {

    private static final FloatObj2LongTable<?> EMPTY = new ImmutableFloatObj2LongTable<>(new FloatObj2LongHashTable<>());

    private final FloatObj2LongTable<C> delegate;

    private ImmutableFloatObj2LongTable(FloatObj2LongTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2LongTable<C> of() {
        return (FloatObj2LongTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2LongTable<C> copyOf(FloatObj2LongTable<C> source) {
        if (source instanceof ImmutableFloatObj2LongTable<?> immutable) {
            return (FloatObj2LongTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatObj2LongHashTable<C> copy = new FloatObj2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatObj2LongTable<>(copy);
    }

    public static <C> FloatObj2LongTable<C> wrap(FloatObj2LongTable<C> target) {
        if (target instanceof ImmutableFloatObj2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatObj2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(float row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(float row, C column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(float row, C column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(float row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(float row, C column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(float row, C column, FloatObjToLongFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjLongConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatObj2LongTableCursor<C> cursor() {
        FloatObj2LongTableCursor<C> cursor = delegate.cursor();
        return new FloatObj2LongTableCursor<>() {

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
