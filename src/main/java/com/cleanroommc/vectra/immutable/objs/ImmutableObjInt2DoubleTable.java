/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntDoubleConsumer;
import com.cleanroommc.vectra.api.function.ObjIntToDoubleFunction;
import com.cleanroommc.vectra.api.table.objs.ObjInt2DoubleTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjInt2DoubleHashTable;

public final class ImmutableObjInt2DoubleTable<R> implements ObjInt2DoubleTable<R>, Immutable {

    private static final ObjInt2DoubleTable<?> EMPTY = new ImmutableObjInt2DoubleTable<>(new ObjInt2DoubleHashTable<>());

    private final ObjInt2DoubleTable<R> delegate;

    private ImmutableObjInt2DoubleTable(ObjInt2DoubleTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2DoubleTable<R> of() {
        return (ObjInt2DoubleTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2DoubleTable<R> copyOf(ObjInt2DoubleTable<R> source) {
        if (source instanceof ImmutableObjInt2DoubleTable<?> immutable) {
            return (ObjInt2DoubleTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjInt2DoubleHashTable<R> copy = new ObjInt2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjInt2DoubleTable<>(copy);
    }

    public static <R> ObjInt2DoubleTable<R> wrap(ObjInt2DoubleTable<R> target) {
        if (target instanceof ImmutableObjInt2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjInt2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(R row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(R row, int column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(R row, int column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(R row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(R row, int column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(R row, int column, ObjIntToDoubleFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntDoubleConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjInt2DoubleTableCursor<R> cursor() {
        ObjInt2DoubleTableCursor<R> cursor = delegate.cursor();
        return new ObjInt2DoubleTableCursor<>() {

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
            public R row() {
                return cursor.row();
            }

            @Override
            public int column() {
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
