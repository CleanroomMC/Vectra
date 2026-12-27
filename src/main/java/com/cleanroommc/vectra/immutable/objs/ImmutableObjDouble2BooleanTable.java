/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjDoubleToBooleanFunction;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2BooleanTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjDouble2BooleanHashTable;

public final class ImmutableObjDouble2BooleanTable<R> implements ObjDouble2BooleanTable<R>, Immutable {

    private static final ObjDouble2BooleanTable<?> EMPTY = new ImmutableObjDouble2BooleanTable<>(new ObjDouble2BooleanHashTable<>());

    private final ObjDouble2BooleanTable<R> delegate;

    private ImmutableObjDouble2BooleanTable(ObjDouble2BooleanTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2BooleanTable<R> of() {
        return (ObjDouble2BooleanTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2BooleanTable<R> copyOf(ObjDouble2BooleanTable<R> source) {
        if (source instanceof ImmutableObjDouble2BooleanTable<?> immutable) {
            return (ObjDouble2BooleanTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjDouble2BooleanHashTable<R> copy = new ObjDouble2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjDouble2BooleanTable<>(copy);
    }

    public static <R> ObjDouble2BooleanTable<R> wrap(ObjDouble2BooleanTable<R> target) {
        if (target instanceof ImmutableObjDouble2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjDouble2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(R row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(R row, double column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(R row, double column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(R row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(R row, double column, ObjDoubleToBooleanFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleBooleanConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjDouble2BooleanTableCursor<R> cursor() {
        ObjDouble2BooleanTableCursor<R> cursor = delegate.cursor();
        return new ObjDouble2BooleanTableCursor<>() {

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
