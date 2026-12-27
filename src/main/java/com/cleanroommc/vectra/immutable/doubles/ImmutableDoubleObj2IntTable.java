/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.doubles;

import com.cleanroommc.vectra.api.function.DoubleObjIntConsumer;
import com.cleanroommc.vectra.api.function.DoubleObjToIntFunction;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2IntTable;
import com.cleanroommc.vectra.api.table.doubles.DoubleObj2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.doubles.DoubleObj2IntHashTable;

public final class ImmutableDoubleObj2IntTable<C> implements DoubleObj2IntTable<C>, Immutable {

    private static final DoubleObj2IntTable<?> EMPTY = new ImmutableDoubleObj2IntTable<>(new DoubleObj2IntHashTable<>());

    private final DoubleObj2IntTable<C> delegate;

    private ImmutableDoubleObj2IntTable(DoubleObj2IntTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2IntTable<C> of() {
        return (DoubleObj2IntTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> DoubleObj2IntTable<C> copyOf(DoubleObj2IntTable<C> source) {
        if (source instanceof ImmutableDoubleObj2IntTable<?> immutable) {
            return (DoubleObj2IntTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        DoubleObj2IntHashTable<C> copy = new DoubleObj2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableDoubleObj2IntTable<>(copy);
    }

    public static <C> DoubleObj2IntTable<C> wrap(DoubleObj2IntTable<C> target) {
        if (target instanceof ImmutableDoubleObj2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableDoubleObj2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(double row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(double row, C column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(double row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(double row, C column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(double row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(double row, C column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(double row, C column, DoubleObjToIntFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(DoubleObjIntConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public DoubleObj2IntTableCursor<C> cursor() {
        DoubleObj2IntTableCursor<C> cursor = delegate.cursor();
        return new DoubleObj2IntTableCursor<>() {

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
