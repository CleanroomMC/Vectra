/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjShortToBooleanFunction;
import com.cleanroommc.vectra.api.table.objs.ObjShort2BooleanTable;
import com.cleanroommc.vectra.api.table.objs.ObjShort2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjShort2BooleanHashTable;

public final class ImmutableObjShort2BooleanTable<R> implements ObjShort2BooleanTable<R>, Immutable {

    private static final ObjShort2BooleanTable<?> EMPTY = new ImmutableObjShort2BooleanTable<>(new ObjShort2BooleanHashTable<>());

    private final ObjShort2BooleanTable<R> delegate;

    private ImmutableObjShort2BooleanTable(ObjShort2BooleanTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2BooleanTable<R> of() {
        return (ObjShort2BooleanTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2BooleanTable<R> copyOf(ObjShort2BooleanTable<R> source) {
        if (source instanceof ImmutableObjShort2BooleanTable<?> immutable) {
            return (ObjShort2BooleanTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjShort2BooleanHashTable<R> copy = new ObjShort2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjShort2BooleanTable<>(copy);
    }

    public static <R> ObjShort2BooleanTable<R> wrap(ObjShort2BooleanTable<R> target) {
        if (target instanceof ImmutableObjShort2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjShort2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(R row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(R row, short column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(R row, short column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(R row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(R row, short column, ObjShortToBooleanFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortBooleanConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjShort2BooleanTableCursor<R> cursor() {
        ObjShort2BooleanTableCursor<R> cursor = delegate.cursor();
        return new ObjShort2BooleanTableCursor<>() {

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
