/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleDoubleConsumer;
import com.cleanroommc.vectra.api.function.ObjDoubleToDoubleFunction;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2DoubleTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjDouble2DoubleHashTable;

public final class ImmutableObjDouble2DoubleTable<R> implements ObjDouble2DoubleTable<R>, Immutable {

    private static final ObjDouble2DoubleTable<?> EMPTY = new ImmutableObjDouble2DoubleTable<>(new ObjDouble2DoubleHashTable<>());

    private final ObjDouble2DoubleTable<R> delegate;

    private ImmutableObjDouble2DoubleTable(ObjDouble2DoubleTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2DoubleTable<R> of() {
        return (ObjDouble2DoubleTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2DoubleTable<R> copyOf(ObjDouble2DoubleTable<R> source) {
        if (source instanceof ImmutableObjDouble2DoubleTable<?> immutable) {
            return (ObjDouble2DoubleTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjDouble2DoubleHashTable<R> copy = new ObjDouble2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjDouble2DoubleTable<>(copy);
    }

    public static <R> ObjDouble2DoubleTable<R> wrap(ObjDouble2DoubleTable<R> target) {
        if (target instanceof ImmutableObjDouble2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjDouble2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(R row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(R row, double column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(R row, double column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(R row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(R row, double column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(R row, double column, ObjDoubleToDoubleFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleDoubleConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjDouble2DoubleTableCursor<R> cursor() {
        ObjDouble2DoubleTableCursor<R> cursor = delegate.cursor();
        return new ObjDouble2DoubleTableCursor<>() {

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
            public double column() {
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
