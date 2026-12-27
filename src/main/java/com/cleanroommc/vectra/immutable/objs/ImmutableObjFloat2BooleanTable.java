/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjFloatBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatToBooleanFunction;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2BooleanTable;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjFloat2BooleanHashTable;

public final class ImmutableObjFloat2BooleanTable<R> implements ObjFloat2BooleanTable<R>, Immutable {

    private static final ObjFloat2BooleanTable<?> EMPTY = new ImmutableObjFloat2BooleanTable<>(new ObjFloat2BooleanHashTable<>());

    private final ObjFloat2BooleanTable<R> delegate;

    private ImmutableObjFloat2BooleanTable(ObjFloat2BooleanTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2BooleanTable<R> of() {
        return (ObjFloat2BooleanTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2BooleanTable<R> copyOf(ObjFloat2BooleanTable<R> source) {
        if (source instanceof ImmutableObjFloat2BooleanTable<?> immutable) {
            return (ObjFloat2BooleanTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjFloat2BooleanHashTable<R> copy = new ObjFloat2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjFloat2BooleanTable<>(copy);
    }

    public static <R> ObjFloat2BooleanTable<R> wrap(ObjFloat2BooleanTable<R> target) {
        if (target instanceof ImmutableObjFloat2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjFloat2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(R row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(R row, float column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(R row, float column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(R row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(R row, float column, ObjFloatToBooleanFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatBooleanConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjFloat2BooleanTableCursor<R> cursor() {
        ObjFloat2BooleanTableCursor<R> cursor = delegate.cursor();
        return new ObjFloat2BooleanTableCursor<>() {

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
