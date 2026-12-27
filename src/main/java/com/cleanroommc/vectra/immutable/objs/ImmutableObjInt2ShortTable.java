/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntShortConsumer;
import com.cleanroommc.vectra.api.function.ObjIntToShortFunction;
import com.cleanroommc.vectra.api.table.objs.ObjInt2ShortTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjInt2ShortHashTable;

public final class ImmutableObjInt2ShortTable<R> implements ObjInt2ShortTable<R>, Immutable {

    private static final ObjInt2ShortTable<?> EMPTY = new ImmutableObjInt2ShortTable<>(new ObjInt2ShortHashTable<>());

    private final ObjInt2ShortTable<R> delegate;

    private ImmutableObjInt2ShortTable(ObjInt2ShortTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2ShortTable<R> of() {
        return (ObjInt2ShortTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2ShortTable<R> copyOf(ObjInt2ShortTable<R> source) {
        if (source instanceof ImmutableObjInt2ShortTable<?> immutable) {
            return (ObjInt2ShortTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjInt2ShortHashTable<R> copy = new ObjInt2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjInt2ShortTable<>(copy);
    }

    public static <R> ObjInt2ShortTable<R> wrap(ObjInt2ShortTable<R> target) {
        if (target instanceof ImmutableObjInt2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjInt2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(R row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(R row, int column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(R row, int column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(R row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(R row, int column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(R row, int column, ObjIntToShortFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntShortConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjInt2ShortTableCursor<R> cursor() {
        ObjInt2ShortTableCursor<R> cursor = delegate.cursor();
        return new ObjInt2ShortTableCursor<>() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
