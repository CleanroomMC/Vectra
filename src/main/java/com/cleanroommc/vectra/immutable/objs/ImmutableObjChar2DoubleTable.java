/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjCharDoubleConsumer;
import com.cleanroommc.vectra.api.function.ObjCharToDoubleFunction;
import com.cleanroommc.vectra.api.table.objs.ObjChar2DoubleTable;
import com.cleanroommc.vectra.api.table.objs.ObjChar2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjChar2DoubleHashTable;

public final class ImmutableObjChar2DoubleTable<R> implements ObjChar2DoubleTable<R>, Immutable {

    private static final ObjChar2DoubleTable<?> EMPTY = new ImmutableObjChar2DoubleTable<>(new ObjChar2DoubleHashTable<>());

    private final ObjChar2DoubleTable<R> delegate;

    private ImmutableObjChar2DoubleTable(ObjChar2DoubleTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2DoubleTable<R> of() {
        return (ObjChar2DoubleTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2DoubleTable<R> copyOf(ObjChar2DoubleTable<R> source) {
        if (source instanceof ImmutableObjChar2DoubleTable<?> immutable) {
            return (ObjChar2DoubleTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjChar2DoubleHashTable<R> copy = new ObjChar2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjChar2DoubleTable<>(copy);
    }

    public static <R> ObjChar2DoubleTable<R> wrap(ObjChar2DoubleTable<R> target) {
        if (target instanceof ImmutableObjChar2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjChar2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(R row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(R row, char column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(R row, char column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(R row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(R row, char column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(R row, char column, ObjCharToDoubleFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharDoubleConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjChar2DoubleTableCursor<R> cursor() {
        ObjChar2DoubleTableCursor<R> cursor = delegate.cursor();
        return new ObjChar2DoubleTableCursor<>() {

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
            public char column() {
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
