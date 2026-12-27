/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjCharFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjCharToFloatFunction;
import com.cleanroommc.vectra.api.table.objs.ObjChar2FloatTable;
import com.cleanroommc.vectra.api.table.objs.ObjChar2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjChar2FloatHashTable;

public final class ImmutableObjChar2FloatTable<R> implements ObjChar2FloatTable<R>, Immutable {

    private static final ObjChar2FloatTable<?> EMPTY = new ImmutableObjChar2FloatTable<>(new ObjChar2FloatHashTable<>());

    private final ObjChar2FloatTable<R> delegate;

    private ImmutableObjChar2FloatTable(ObjChar2FloatTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2FloatTable<R> of() {
        return (ObjChar2FloatTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2FloatTable<R> copyOf(ObjChar2FloatTable<R> source) {
        if (source instanceof ImmutableObjChar2FloatTable<?> immutable) {
            return (ObjChar2FloatTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjChar2FloatHashTable<R> copy = new ObjChar2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjChar2FloatTable<>(copy);
    }

    public static <R> ObjChar2FloatTable<R> wrap(ObjChar2FloatTable<R> target) {
        if (target instanceof ImmutableObjChar2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjChar2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(R row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(R row, char column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(R row, char column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(R row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(R row, char column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(R row, char column, ObjCharToFloatFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharFloatConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjChar2FloatTableCursor<R> cursor() {
        ObjChar2FloatTableCursor<R> cursor = delegate.cursor();
        return new ObjChar2FloatTableCursor<>() {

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
