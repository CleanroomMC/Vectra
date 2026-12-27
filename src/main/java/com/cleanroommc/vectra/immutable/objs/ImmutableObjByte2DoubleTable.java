/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjByteDoubleConsumer;
import com.cleanroommc.vectra.api.function.ObjByteToDoubleFunction;
import com.cleanroommc.vectra.api.table.objs.ObjByte2DoubleTable;
import com.cleanroommc.vectra.api.table.objs.ObjByte2DoubleTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjByte2DoubleHashTable;

public final class ImmutableObjByte2DoubleTable<R> implements ObjByte2DoubleTable<R>, Immutable {

    private static final ObjByte2DoubleTable<?> EMPTY = new ImmutableObjByte2DoubleTable<>(new ObjByte2DoubleHashTable<>());

    private final ObjByte2DoubleTable<R> delegate;

    private ImmutableObjByte2DoubleTable(ObjByte2DoubleTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2DoubleTable<R> of() {
        return (ObjByte2DoubleTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2DoubleTable<R> copyOf(ObjByte2DoubleTable<R> source) {
        if (source instanceof ImmutableObjByte2DoubleTable<?> immutable) {
            return (ObjByte2DoubleTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjByte2DoubleHashTable<R> copy = new ObjByte2DoubleHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjByte2DoubleTable<>(copy);
    }

    public static <R> ObjByte2DoubleTable<R> wrap(ObjByte2DoubleTable<R> target) {
        if (target instanceof ImmutableObjByte2DoubleTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjByte2DoubleTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public double get(R row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public double getOrDefault(R row, byte column, double fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public double put(R row, byte column, double value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double remove(R row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double addAndGet(R row, byte column, double delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double computeIfAbsent(R row, byte column, ObjByteToDoubleFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteDoubleConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjByte2DoubleTableCursor<R> cursor() {
        ObjByte2DoubleTableCursor<R> cursor = delegate.cursor();
        return new ObjByte2DoubleTableCursor<>() {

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
            public byte column() {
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
