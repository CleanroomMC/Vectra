/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjObjDoubleConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjObj2DoubleTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjObj2DoubleHashTable;

import java.util.function.ToDoubleBiFunction;

public final class ImmutableObjObj2DoubleTable<R, C> implements ObjObj2DoubleTable<R, C>, Immutable {

    private static final ObjObj2DoubleTable<?, ?> EMPTY = new ImmutableObjObj2DoubleTable<>(new ObjObj2DoubleHashTable<>());

    private final ObjObj2DoubleTable<R, C> delegate;

    private ImmutableObjObj2DoubleTable(ObjObj2DoubleTable<R, C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2DoubleTable<R, C> of() {
        return (ObjObj2DoubleTable<R, C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2DoubleTable<R, C> copyOf(ObjObj2DoubleTable<R, C> source) {
        if (source instanceof ImmutableObjObj2DoubleTable<?, ?> immutable) {
            return (ObjObj2DoubleTable<R, C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjObj2DoubleHashTable<R, C> copy = new ObjObj2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjObj2DoubleTable<>(copy);
    }

    public static <R, C> ObjObj2DoubleTable<R, C> wrap(ObjObj2DoubleTable<R, C> target) {
        if (target instanceof ImmutableObjObj2DoubleTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjObj2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(R row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(R row, C column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(R row, C column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(R row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(R row, C column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(R row, C column, ToDoubleBiFunction<? super R, ? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjObjDoubleConsumer<? super R, ? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjObj2DoubleTableCursor<R, C> cursor() {
        ObjObj2DoubleTableCursor<R, C> cursor = delegate.cursor();
        return new ObjObj2DoubleTableCursor<>() {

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
