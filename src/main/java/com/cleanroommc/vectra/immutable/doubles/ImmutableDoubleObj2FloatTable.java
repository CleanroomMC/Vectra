/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjFloatConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjToFloatFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2FloatTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleObj2FloatHashTable;

public final class ImmutableDoubleObj2FloatTable<C> implements DoubleObj2FloatTable<C>, Immutable {

    private static final DoubleObj2FloatTable<?> EMPTY = new ImmutableDoubleObj2FloatTable<>(new DoubleObj2FloatHashTable<>());

    private final DoubleObj2FloatTable<C> delegate;

    private ImmutableDoubleObj2FloatTable(DoubleObj2FloatTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2FloatTable<C> of() {
        return (DoubleObj2FloatTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2FloatTable<C> copyOf(DoubleObj2FloatTable<C> source) {
        if (source instanceof ImmutableDoubleObj2FloatTable<?> immutable) {
            return (DoubleObj2FloatTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleObj2FloatHashTable<C> copy = new DoubleObj2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleObj2FloatTable<>(copy);
    }

    public static <C> DoubleObj2FloatTable<C> wrap(DoubleObj2FloatTable<C> target) {
        if (target instanceof ImmutableDoubleObj2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleObj2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(double row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(double row, C column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(double row, C column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(double row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(double row, C column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(double row, C column, DoubleObjToFloatFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjFloatConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleObj2FloatTableCursor<C> cursor() {
        DoubleObj2FloatTableCursor<C> cursor = delegate.cursor();
        return new DoubleObj2FloatTableCursor<>() {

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
            public double row() {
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
