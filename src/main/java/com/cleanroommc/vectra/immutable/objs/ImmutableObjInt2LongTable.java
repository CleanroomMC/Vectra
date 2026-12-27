/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntLongConsumer;
import com.cleanroommc.vectra.api.function.ObjIntToLongFunction;
import com.cleanroommc.vectra.api.table.objs.ObjInt2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjInt2LongHashTable;

public final class ImmutableObjInt2LongTable<R> implements ObjInt2LongTable<R>, Immutable {

    private static final ObjInt2LongTable<?> EMPTY = new ImmutableObjInt2LongTable<>(new ObjInt2LongHashTable<>());

    private final ObjInt2LongTable<R> delegate;

    private ImmutableObjInt2LongTable(ObjInt2LongTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2LongTable<R> of() {
        return (ObjInt2LongTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2LongTable<R> copyOf(ObjInt2LongTable<R> source) {
        if (source instanceof ImmutableObjInt2LongTable<?> immutable) {
            return (ObjInt2LongTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjInt2LongHashTable<R> copy = new ObjInt2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjInt2LongTable<>(copy);
    }

    public static <R> ObjInt2LongTable<R> wrap(ObjInt2LongTable<R> target) {
        if (target instanceof ImmutableObjInt2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjInt2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(R row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(R row, int column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(R row, int column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(R row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(R row, int column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(R row, int column, ObjIntToLongFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntLongConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjInt2LongTableCursor<R> cursor() {
        ObjInt2LongTableCursor<R> cursor = delegate.cursor();
        return new ObjInt2LongTableCursor<>() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
