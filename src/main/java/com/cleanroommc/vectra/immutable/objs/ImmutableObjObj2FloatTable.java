/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ToFloatBiFunction;
import com.cleanroommc.vectra.api.table.objs.ObjObj2FloatTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjObj2FloatHashTable;

public final class ImmutableObjObj2FloatTable<R, C> implements ObjObj2FloatTable<R, C>, Immutable {

    private static final ObjObj2FloatTable<?, ?> EMPTY = new ImmutableObjObj2FloatTable<>(new ObjObj2FloatHashTable<>());

    private final ObjObj2FloatTable<R, C> delegate;

    private ImmutableObjObj2FloatTable(ObjObj2FloatTable<R, C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2FloatTable<R, C> of() {
        return (ObjObj2FloatTable<R, C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2FloatTable<R, C> copyOf(ObjObj2FloatTable<R, C> source) {
        if (source instanceof ImmutableObjObj2FloatTable<?, ?> immutable) {
            return (ObjObj2FloatTable<R, C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjObj2FloatHashTable<R, C> copy = new ObjObj2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjObj2FloatTable<>(copy);
    }

    public static <R, C> ObjObj2FloatTable<R, C> wrap(ObjObj2FloatTable<R, C> target) {
        if (target instanceof ImmutableObjObj2FloatTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjObj2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(R row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(R row, C column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(R row, C column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(R row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(R row, C column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(R row, C column, ToFloatBiFunction<? super R, ? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjObjFloatConsumer<? super R, ? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjObj2FloatTableCursor<R, C> cursor() {
        ObjObj2FloatTableCursor<R, C> cursor = delegate.cursor();
        return new ObjObj2FloatTableCursor<>() {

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
