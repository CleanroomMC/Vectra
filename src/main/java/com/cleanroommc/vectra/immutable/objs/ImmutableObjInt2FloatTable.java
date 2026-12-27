/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjIntToFloatFunction;
import com.cleanroommc.vectra.api.table.objs.ObjInt2FloatTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjInt2FloatHashTable;

public final class ImmutableObjInt2FloatTable<R> implements ObjInt2FloatTable<R>, Immutable {

    private static final ObjInt2FloatTable<?> EMPTY = new ImmutableObjInt2FloatTable<>(new ObjInt2FloatHashTable<>());

    private final ObjInt2FloatTable<R> delegate;

    private ImmutableObjInt2FloatTable(ObjInt2FloatTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2FloatTable<R> of() {
        return (ObjInt2FloatTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2FloatTable<R> copyOf(ObjInt2FloatTable<R> source) {
        if (source instanceof ImmutableObjInt2FloatTable<?> immutable) {
            return (ObjInt2FloatTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjInt2FloatHashTable<R> copy = new ObjInt2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjInt2FloatTable<>(copy);
    }

    public static <R> ObjInt2FloatTable<R> wrap(ObjInt2FloatTable<R> target) {
        if (target instanceof ImmutableObjInt2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjInt2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(R row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(R row, int column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(R row, int column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(R row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(R row, int column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(R row, int column, ObjIntToFloatFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntFloatConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjInt2FloatTableCursor<R> cursor() {
        ObjInt2FloatTableCursor<R> cursor = delegate.cursor();
        return new ObjInt2FloatTableCursor<>() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
