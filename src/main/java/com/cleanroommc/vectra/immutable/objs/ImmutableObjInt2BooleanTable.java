/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjIntToBooleanFunction;
import com.cleanroommc.vectra.api.table.objs.ObjInt2BooleanTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjInt2BooleanHashTable;

public final class ImmutableObjInt2BooleanTable<R> implements ObjInt2BooleanTable<R>, Immutable {

    private static final ObjInt2BooleanTable<?> EMPTY = new ImmutableObjInt2BooleanTable<>(new ObjInt2BooleanHashTable<>());

    private final ObjInt2BooleanTable<R> delegate;

    private ImmutableObjInt2BooleanTable(ObjInt2BooleanTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2BooleanTable<R> of() {
        return (ObjInt2BooleanTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2BooleanTable<R> copyOf(ObjInt2BooleanTable<R> source) {
        if (source instanceof ImmutableObjInt2BooleanTable<?> immutable) {
            return (ObjInt2BooleanTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjInt2BooleanHashTable<R> copy = new ObjInt2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjInt2BooleanTable<>(copy);
    }

    public static <R> ObjInt2BooleanTable<R> wrap(ObjInt2BooleanTable<R> target) {
        if (target instanceof ImmutableObjInt2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjInt2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(R row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(R row, int column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(R row, int column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(R row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(R row, int column, ObjIntToBooleanFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntBooleanConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjInt2BooleanTableCursor<R> cursor() {
        ObjInt2BooleanTableCursor<R> cursor = delegate.cursor();
        return new ObjInt2BooleanTableCursor<>() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
