/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjDoubleToFloatFunction;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2FloatTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjDouble2FloatHashTable;

public final class ImmutableObjDouble2FloatTable<R> implements ObjDouble2FloatTable<R>, Immutable {

    private static final ObjDouble2FloatTable<?> EMPTY = new ImmutableObjDouble2FloatTable<>(new ObjDouble2FloatHashTable<>());

    private final ObjDouble2FloatTable<R> delegate;

    private ImmutableObjDouble2FloatTable(ObjDouble2FloatTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2FloatTable<R> of() {
        return (ObjDouble2FloatTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2FloatTable<R> copyOf(ObjDouble2FloatTable<R> source) {
        if (source instanceof ImmutableObjDouble2FloatTable<?> immutable) {
            return (ObjDouble2FloatTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjDouble2FloatHashTable<R> copy = new ObjDouble2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjDouble2FloatTable<>(copy);
    }

    public static <R> ObjDouble2FloatTable<R> wrap(ObjDouble2FloatTable<R> target) {
        if (target instanceof ImmutableObjDouble2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjDouble2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(R row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(R row, double column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(R row, double column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(R row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(R row, double column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(R row, double column, ObjDoubleToFloatFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleFloatConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjDouble2FloatTableCursor<R> cursor() {
        ObjDouble2FloatTableCursor<R> cursor = delegate.cursor();
        return new ObjDouble2FloatTableCursor<>() {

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
