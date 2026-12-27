/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortShortConsumer;
import com.cleanroommc.vectra.api.function.ObjShortToShortFunction;
import com.cleanroommc.vectra.api.table.objs.ObjShort2ShortTable;
import com.cleanroommc.vectra.api.table.objs.ObjShort2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjShort2ShortHashTable;

public final class ImmutableObjShort2ShortTable<R> implements ObjShort2ShortTable<R>, Immutable {

    private static final ObjShort2ShortTable<?> EMPTY = new ImmutableObjShort2ShortTable<>(new ObjShort2ShortHashTable<>());

    private final ObjShort2ShortTable<R> delegate;

    private ImmutableObjShort2ShortTable(ObjShort2ShortTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2ShortTable<R> of() {
        return (ObjShort2ShortTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2ShortTable<R> copyOf(ObjShort2ShortTable<R> source) {
        if (source instanceof ImmutableObjShort2ShortTable<?> immutable) {
            return (ObjShort2ShortTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjShort2ShortHashTable<R> copy = new ObjShort2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjShort2ShortTable<>(copy);
    }

    public static <R> ObjShort2ShortTable<R> wrap(ObjShort2ShortTable<R> target) {
        if (target instanceof ImmutableObjShort2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjShort2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(R row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(R row, short column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(R row, short column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(R row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(R row, short column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(R row, short column, ObjShortToShortFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortShortConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjShort2ShortTableCursor<R> cursor() {
        ObjShort2ShortTableCursor<R> cursor = delegate.cursor();
        return new ObjShort2ShortTableCursor<>() {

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
