/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongDoubleConsumer;
import com.cleanroommc.vectra.api.function.ObjLongToDoubleFunction;
import com.cleanroommc.vectra.api.table.objs.ObjLong2DoubleTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjLong2DoubleHashTable;

public final class ImmutableObjLong2DoubleTable<R> implements ObjLong2DoubleTable<R>, Immutable {

    private static final ObjLong2DoubleTable<?> EMPTY = new ImmutableObjLong2DoubleTable<>(new ObjLong2DoubleHashTable<>());

    private final ObjLong2DoubleTable<R> delegate;

    private ImmutableObjLong2DoubleTable(ObjLong2DoubleTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2DoubleTable<R> of() {
        return (ObjLong2DoubleTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2DoubleTable<R> copyOf(ObjLong2DoubleTable<R> source) {
        if (source instanceof ImmutableObjLong2DoubleTable<?> immutable) {
            return (ObjLong2DoubleTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjLong2DoubleHashTable<R> copy = new ObjLong2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjLong2DoubleTable<>(copy);
    }

    public static <R> ObjLong2DoubleTable<R> wrap(ObjLong2DoubleTable<R> target) {
        if (target instanceof ImmutableObjLong2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjLong2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(R row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(R row, long column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(R row, long column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(R row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(R row, long column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(R row, long column, ObjLongToDoubleFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongDoubleConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjLong2DoubleTableCursor<R> cursor() {
        ObjLong2DoubleTableCursor<R> cursor = delegate.cursor();
        return new ObjLong2DoubleTableCursor<>() {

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
            public long column() {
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
