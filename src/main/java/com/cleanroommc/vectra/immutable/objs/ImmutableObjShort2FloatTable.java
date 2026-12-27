/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjShortToFloatFunction;
import com.cleanroommc.vectra.api.table.objs.ObjShort2FloatTable;
import com.cleanroommc.vectra.api.table.objs.ObjShort2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjShort2FloatHashTable;

public final class ImmutableObjShort2FloatTable<R> implements ObjShort2FloatTable<R>, Immutable {

    private static final ObjShort2FloatTable<?> EMPTY = new ImmutableObjShort2FloatTable<>(new ObjShort2FloatHashTable<>());

    private final ObjShort2FloatTable<R> delegate;

    private ImmutableObjShort2FloatTable(ObjShort2FloatTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2FloatTable<R> of() {
        return (ObjShort2FloatTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2FloatTable<R> copyOf(ObjShort2FloatTable<R> source) {
        if (source instanceof ImmutableObjShort2FloatTable<?> immutable) {
            return (ObjShort2FloatTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjShort2FloatHashTable<R> copy = new ObjShort2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjShort2FloatTable<>(copy);
    }

    public static <R> ObjShort2FloatTable<R> wrap(ObjShort2FloatTable<R> target) {
        if (target instanceof ImmutableObjShort2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjShort2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(R row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(R row, short column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(R row, short column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(R row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(R row, short column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(R row, short column, ObjShortToFloatFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortFloatConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjShort2FloatTableCursor<R> cursor() {
        ObjShort2FloatTableCursor<R> cursor = delegate.cursor();
        return new ObjShort2FloatTableCursor<>() {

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
