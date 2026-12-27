/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjLongToFloatFunction;
import com.cleanroommc.vectra.api.table.objs.ObjLong2FloatTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjLong2FloatHashTable;

public final class ImmutableObjLong2FloatTable<R> implements ObjLong2FloatTable<R>, Immutable {

    private static final ObjLong2FloatTable<?> EMPTY = new ImmutableObjLong2FloatTable<>(new ObjLong2FloatHashTable<>());

    private final ObjLong2FloatTable<R> delegate;

    private ImmutableObjLong2FloatTable(ObjLong2FloatTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2FloatTable<R> of() {
        return (ObjLong2FloatTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2FloatTable<R> copyOf(ObjLong2FloatTable<R> source) {
        if (source instanceof ImmutableObjLong2FloatTable<?> immutable) {
            return (ObjLong2FloatTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjLong2FloatHashTable<R> copy = new ObjLong2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjLong2FloatTable<>(copy);
    }

    public static <R> ObjLong2FloatTable<R> wrap(ObjLong2FloatTable<R> target) {
        if (target instanceof ImmutableObjLong2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjLong2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(R row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(R row, long column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(R row, long column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(R row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(R row, long column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(R row, long column, ObjLongToFloatFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongFloatConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjLong2FloatTableCursor<R> cursor() {
        ObjLong2FloatTableCursor<R> cursor = delegate.cursor();
        return new ObjLong2FloatTableCursor<>() {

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
