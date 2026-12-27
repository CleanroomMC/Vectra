/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatObjDoubleConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToDoubleFunction;
import com.cleanroommc.vectra.api.table.floats.FloatObj2DoubleTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatObj2DoubleHashTable;

public final class ImmutableFloatObj2DoubleTable<C> implements FloatObj2DoubleTable<C>, Immutable {

    private static final FloatObj2DoubleTable<?> EMPTY = new ImmutableFloatObj2DoubleTable<>(new FloatObj2DoubleHashTable<>());

    private final FloatObj2DoubleTable<C> delegate;

    private ImmutableFloatObj2DoubleTable(FloatObj2DoubleTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2DoubleTable<C> of() {
        return (FloatObj2DoubleTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2DoubleTable<C> copyOf(FloatObj2DoubleTable<C> source) {
        if (source instanceof ImmutableFloatObj2DoubleTable<?> immutable) {
            return (FloatObj2DoubleTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatObj2DoubleHashTable<C> copy = new FloatObj2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatObj2DoubleTable<>(copy);
    }

    public static <C> FloatObj2DoubleTable<C> wrap(FloatObj2DoubleTable<C> target) {
        if (target instanceof ImmutableFloatObj2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatObj2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(float row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(float row, C column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(float row, C column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(float row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(float row, C column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(float row, C column, FloatObjToDoubleFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjDoubleConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatObj2DoubleTableCursor<C> cursor() {
        FloatObj2DoubleTableCursor<C> cursor = delegate.cursor();
        return new FloatObj2DoubleTableCursor<>() {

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
            public double value() {
                return cursor.value();
            }

            @Override
            public void value(double value) {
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
