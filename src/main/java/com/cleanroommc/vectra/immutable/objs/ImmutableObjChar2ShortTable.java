/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjCharShortConsumer;
import com.cleanroommc.vectra.api.function.ObjCharToShortFunction;
import com.cleanroommc.vectra.api.table.objs.ObjChar2ShortTable;
import com.cleanroommc.vectra.api.table.objs.ObjChar2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjChar2ShortHashTable;

public final class ImmutableObjChar2ShortTable<R> implements ObjChar2ShortTable<R>, Immutable {

    private static final ObjChar2ShortTable<?> EMPTY = new ImmutableObjChar2ShortTable<>(new ObjChar2ShortHashTable<>());

    private final ObjChar2ShortTable<R> delegate;

    private ImmutableObjChar2ShortTable(ObjChar2ShortTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2ShortTable<R> of() {
        return (ObjChar2ShortTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2ShortTable<R> copyOf(ObjChar2ShortTable<R> source) {
        if (source instanceof ImmutableObjChar2ShortTable<?> immutable) {
            return (ObjChar2ShortTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjChar2ShortHashTable<R> copy = new ObjChar2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjChar2ShortTable<>(copy);
    }

    public static <R> ObjChar2ShortTable<R> wrap(ObjChar2ShortTable<R> target) {
        if (target instanceof ImmutableObjChar2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjChar2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(R row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(R row, char column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(R row, char column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(R row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(R row, char column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(R row, char column, ObjCharToShortFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharShortConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjChar2ShortTableCursor<R> cursor() {
        ObjChar2ShortTableCursor<R> cursor = delegate.cursor();
        return new ObjChar2ShortTableCursor<>() {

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
            public char column() {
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
