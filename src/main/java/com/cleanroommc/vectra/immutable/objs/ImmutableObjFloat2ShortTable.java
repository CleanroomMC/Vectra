/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjFloatShortConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatToShortFunction;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2ShortTable;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjFloat2ShortHashTable;

public final class ImmutableObjFloat2ShortTable<R> implements ObjFloat2ShortTable<R>, Immutable {

    private static final ObjFloat2ShortTable<?> EMPTY = new ImmutableObjFloat2ShortTable<>(new ObjFloat2ShortHashTable<>());

    private final ObjFloat2ShortTable<R> delegate;

    private ImmutableObjFloat2ShortTable(ObjFloat2ShortTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2ShortTable<R> of() {
        return (ObjFloat2ShortTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2ShortTable<R> copyOf(ObjFloat2ShortTable<R> source) {
        if (source instanceof ImmutableObjFloat2ShortTable<?> immutable) {
            return (ObjFloat2ShortTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjFloat2ShortHashTable<R> copy = new ObjFloat2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjFloat2ShortTable<>(copy);
    }

    public static <R> ObjFloat2ShortTable<R> wrap(ObjFloat2ShortTable<R> target) {
        if (target instanceof ImmutableObjFloat2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjFloat2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(R row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(R row, float column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(R row, float column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(R row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(R row, float column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(R row, float column, ObjFloatToShortFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatShortConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjFloat2ShortTableCursor<R> cursor() {
        ObjFloat2ShortTableCursor<R> cursor = delegate.cursor();
        return new ObjFloat2ShortTableCursor<>() {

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
