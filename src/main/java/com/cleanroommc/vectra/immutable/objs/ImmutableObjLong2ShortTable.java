/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongShortConsumer;
import com.cleanroommc.vectra.api.function.ObjLongToShortFunction;
import com.cleanroommc.vectra.api.table.objs.ObjLong2ShortTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjLong2ShortHashTable;

public final class ImmutableObjLong2ShortTable<R> implements ObjLong2ShortTable<R>, Immutable {

    private static final ObjLong2ShortTable<?> EMPTY = new ImmutableObjLong2ShortTable<>(new ObjLong2ShortHashTable<>());

    private final ObjLong2ShortTable<R> delegate;

    private ImmutableObjLong2ShortTable(ObjLong2ShortTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2ShortTable<R> of() {
        return (ObjLong2ShortTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2ShortTable<R> copyOf(ObjLong2ShortTable<R> source) {
        if (source instanceof ImmutableObjLong2ShortTable<?> immutable) {
            return (ObjLong2ShortTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjLong2ShortHashTable<R> copy = new ObjLong2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjLong2ShortTable<>(copy);
    }

    public static <R> ObjLong2ShortTable<R> wrap(ObjLong2ShortTable<R> target) {
        if (target instanceof ImmutableObjLong2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjLong2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(R row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(R row, long column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(R row, long column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(R row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(R row, long column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(R row, long column, ObjLongToShortFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongShortConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjLong2ShortTableCursor<R> cursor() {
        ObjLong2ShortTableCursor<R> cursor = delegate.cursor();
        return new ObjLong2ShortTableCursor<>() {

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
