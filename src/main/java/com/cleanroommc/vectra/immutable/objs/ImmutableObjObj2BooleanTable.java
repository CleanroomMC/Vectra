/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ToBooleanBiFunction;
import com.cleanroommc.vectra.api.table.objs.ObjObj2BooleanTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjObj2BooleanHashTable;

public final class ImmutableObjObj2BooleanTable<R, C> implements ObjObj2BooleanTable<R, C>, Immutable {

    private static final ObjObj2BooleanTable<?, ?> EMPTY = new ImmutableObjObj2BooleanTable<>(new ObjObj2BooleanHashTable<>());

    private final ObjObj2BooleanTable<R, C> delegate;

    private ImmutableObjObj2BooleanTable(ObjObj2BooleanTable<R, C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2BooleanTable<R, C> of() {
        return (ObjObj2BooleanTable<R, C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2BooleanTable<R, C> copyOf(ObjObj2BooleanTable<R, C> source) {
        if (source instanceof ImmutableObjObj2BooleanTable<?, ?> immutable) {
            return (ObjObj2BooleanTable<R, C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjObj2BooleanHashTable<R, C> copy = new ObjObj2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjObj2BooleanTable<>(copy);
    }

    public static <R, C> ObjObj2BooleanTable<R, C> wrap(ObjObj2BooleanTable<R, C> target) {
        if (target instanceof ImmutableObjObj2BooleanTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjObj2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(R row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(R row, C column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(R row, C column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(R row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(R row, C column, ToBooleanBiFunction<? super R, ? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjObjBooleanConsumer<? super R, ? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjObj2BooleanTableCursor<R, C> cursor() {
        ObjObj2BooleanTableCursor<R, C> cursor = delegate.cursor();
        return new ObjObj2BooleanTableCursor<>() {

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
