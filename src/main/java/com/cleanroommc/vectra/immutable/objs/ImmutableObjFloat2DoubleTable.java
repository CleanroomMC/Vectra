/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjFloatDoubleConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatToDoubleFunction;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2DoubleTable;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjFloat2DoubleHashTable;

public final class ImmutableObjFloat2DoubleTable<R> implements ObjFloat2DoubleTable<R>, Immutable {

    private static final ObjFloat2DoubleTable<?> EMPTY = new ImmutableObjFloat2DoubleTable<>(new ObjFloat2DoubleHashTable<>());

    private final ObjFloat2DoubleTable<R> delegate;

    private ImmutableObjFloat2DoubleTable(ObjFloat2DoubleTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2DoubleTable<R> of() {
        return (ObjFloat2DoubleTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2DoubleTable<R> copyOf(ObjFloat2DoubleTable<R> source) {
        if (source instanceof ImmutableObjFloat2DoubleTable<?> immutable) {
            return (ObjFloat2DoubleTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjFloat2DoubleHashTable<R> copy = new ObjFloat2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjFloat2DoubleTable<>(copy);
    }

    public static <R> ObjFloat2DoubleTable<R> wrap(ObjFloat2DoubleTable<R> target) {
        if (target instanceof ImmutableObjFloat2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjFloat2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(R row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(R row, float column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(R row, float column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(R row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(R row, float column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(R row, float column, ObjFloatToDoubleFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatDoubleConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjFloat2DoubleTableCursor<R> cursor() {
        ObjFloat2DoubleTableCursor<R> cursor = delegate.cursor();
        return new ObjFloat2DoubleTableCursor<>() {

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
            public float column() {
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
