/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleShortConsumer;
import com.cleanroommc.vectra.api.function.ObjDoubleToShortFunction;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2ShortTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjDouble2ShortHashTable;

public final class ImmutableObjDouble2ShortTable<R> implements ObjDouble2ShortTable<R>, Immutable {

    private static final ObjDouble2ShortTable<?> EMPTY = new ImmutableObjDouble2ShortTable<>(new ObjDouble2ShortHashTable<>());

    private final ObjDouble2ShortTable<R> delegate;

    private ImmutableObjDouble2ShortTable(ObjDouble2ShortTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2ShortTable<R> of() {
        return (ObjDouble2ShortTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2ShortTable<R> copyOf(ObjDouble2ShortTable<R> source) {
        if (source instanceof ImmutableObjDouble2ShortTable<?> immutable) {
            return (ObjDouble2ShortTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjDouble2ShortHashTable<R> copy = new ObjDouble2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjDouble2ShortTable<>(copy);
    }

    public static <R> ObjDouble2ShortTable<R> wrap(ObjDouble2ShortTable<R> target) {
        if (target instanceof ImmutableObjDouble2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjDouble2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(R row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(R row, double column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(R row, double column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(R row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(R row, double column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(R row, double column, ObjDoubleToShortFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleShortConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjDouble2ShortTableCursor<R> cursor() {
        ObjDouble2ShortTableCursor<R> cursor = delegate.cursor();
        return new ObjDouble2ShortTableCursor<>() {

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
