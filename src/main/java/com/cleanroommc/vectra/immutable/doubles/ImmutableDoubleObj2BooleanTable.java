/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjToBooleanFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2BooleanTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleObj2BooleanHashTable;

public final class ImmutableDoubleObj2BooleanTable<C> implements DoubleObj2BooleanTable<C>, Immutable {

    private static final DoubleObj2BooleanTable<?> EMPTY = new ImmutableDoubleObj2BooleanTable<>(new DoubleObj2BooleanHashTable<>());

    private final DoubleObj2BooleanTable<C> delegate;

    private ImmutableDoubleObj2BooleanTable(DoubleObj2BooleanTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2BooleanTable<C> of() {
        return (DoubleObj2BooleanTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2BooleanTable<C> copyOf(DoubleObj2BooleanTable<C> source) {
        if (source instanceof ImmutableDoubleObj2BooleanTable<?> immutable) {
            return (DoubleObj2BooleanTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleObj2BooleanHashTable<C> copy = new DoubleObj2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleObj2BooleanTable<>(copy);
    }

    public static <C> DoubleObj2BooleanTable<C> wrap(DoubleObj2BooleanTable<C> target) {
        if (target instanceof ImmutableDoubleObj2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleObj2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(double row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(double row, C column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(double row, C column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(double row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(double row, C column, DoubleObjToBooleanFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjBooleanConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleObj2BooleanTableCursor<C> cursor() {
        DoubleObj2BooleanTableCursor<C> cursor = delegate.cursor();
        return new DoubleObj2BooleanTableCursor<>() {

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
