/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjLongToBooleanFunction;
import com.cleanroommc.vectra.api.table.objs.ObjLong2BooleanTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjLong2BooleanHashTable;

public final class ImmutableObjLong2BooleanTable<R> implements ObjLong2BooleanTable<R>, Immutable {

    private static final ObjLong2BooleanTable<?> EMPTY = new ImmutableObjLong2BooleanTable<>(new ObjLong2BooleanHashTable<>());

    private final ObjLong2BooleanTable<R> delegate;

    private ImmutableObjLong2BooleanTable(ObjLong2BooleanTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2BooleanTable<R> of() {
        return (ObjLong2BooleanTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2BooleanTable<R> copyOf(ObjLong2BooleanTable<R> source) {
        if (source instanceof ImmutableObjLong2BooleanTable<?> immutable) {
            return (ObjLong2BooleanTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjLong2BooleanHashTable<R> copy = new ObjLong2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjLong2BooleanTable<>(copy);
    }

    public static <R> ObjLong2BooleanTable<R> wrap(ObjLong2BooleanTable<R> target) {
        if (target instanceof ImmutableObjLong2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjLong2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(R row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(R row, long column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(R row, long column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(R row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(R row, long column, ObjLongToBooleanFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongBooleanConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjLong2BooleanTableCursor<R> cursor() {
        ObjLong2BooleanTableCursor<R> cursor = delegate.cursor();
        return new ObjLong2BooleanTableCursor<>() {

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
