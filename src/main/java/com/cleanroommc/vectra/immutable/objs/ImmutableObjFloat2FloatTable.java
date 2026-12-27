/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjFloatFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatToFloatFunction;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2FloatTable;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjFloat2FloatHashTable;

public final class ImmutableObjFloat2FloatTable<R> implements ObjFloat2FloatTable<R>, Immutable {

    private static final ObjFloat2FloatTable<?> EMPTY = new ImmutableObjFloat2FloatTable<>(new ObjFloat2FloatHashTable<>());

    private final ObjFloat2FloatTable<R> delegate;

    private ImmutableObjFloat2FloatTable(ObjFloat2FloatTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2FloatTable<R> of() {
        return (ObjFloat2FloatTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2FloatTable<R> copyOf(ObjFloat2FloatTable<R> source) {
        if (source instanceof ImmutableObjFloat2FloatTable<?> immutable) {
            return (ObjFloat2FloatTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjFloat2FloatHashTable<R> copy = new ObjFloat2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjFloat2FloatTable<>(copy);
    }

    public static <R> ObjFloat2FloatTable<R> wrap(ObjFloat2FloatTable<R> target) {
        if (target instanceof ImmutableObjFloat2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjFloat2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(R row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(R row, float column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(R row, float column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(R row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(R row, float column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(R row, float column, ObjFloatToFloatFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatFloatConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjFloat2FloatTableCursor<R> cursor() {
        ObjFloat2FloatTableCursor<R> cursor = delegate.cursor();
        return new ObjFloat2FloatTableCursor<>() {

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
