/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortDoubleConsumer;
import com.cleanroommc.vectra.api.function.ObjShortToDoubleFunction;
import com.cleanroommc.vectra.api.table.objs.ObjShort2DoubleTable;
import com.cleanroommc.vectra.api.table.objs.ObjShort2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjShort2DoubleHashTable;

public final class ImmutableObjShort2DoubleTable<R> implements ObjShort2DoubleTable<R>, Immutable {

    private static final ObjShort2DoubleTable<?> EMPTY = new ImmutableObjShort2DoubleTable<>(new ObjShort2DoubleHashTable<>());

    private final ObjShort2DoubleTable<R> delegate;

    private ImmutableObjShort2DoubleTable(ObjShort2DoubleTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2DoubleTable<R> of() {
        return (ObjShort2DoubleTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2DoubleTable<R> copyOf(ObjShort2DoubleTable<R> source) {
        if (source instanceof ImmutableObjShort2DoubleTable<?> immutable) {
            return (ObjShort2DoubleTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjShort2DoubleHashTable<R> copy = new ObjShort2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjShort2DoubleTable<>(copy);
    }

    public static <R> ObjShort2DoubleTable<R> wrap(ObjShort2DoubleTable<R> target) {
        if (target instanceof ImmutableObjShort2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjShort2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(R row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(R row, short column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(R row, short column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(R row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(R row, short column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(R row, short column, ObjShortToDoubleFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortDoubleConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjShort2DoubleTableCursor<R> cursor() {
        ObjShort2DoubleTableCursor<R> cursor = delegate.cursor();
        return new ObjShort2DoubleTableCursor<>() {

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
            public short column() {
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
