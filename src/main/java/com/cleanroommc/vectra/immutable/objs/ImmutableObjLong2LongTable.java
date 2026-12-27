/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongLongConsumer;
import com.cleanroommc.vectra.api.function.ObjLongToLongFunction;
import com.cleanroommc.vectra.api.table.objs.ObjLong2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjLong2LongHashTable;

public final class ImmutableObjLong2LongTable<R> implements ObjLong2LongTable<R>, Immutable {

    private static final ObjLong2LongTable<?> EMPTY = new ImmutableObjLong2LongTable<>(new ObjLong2LongHashTable<>());

    private final ObjLong2LongTable<R> delegate;

    private ImmutableObjLong2LongTable(ObjLong2LongTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2LongTable<R> of() {
        return (ObjLong2LongTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2LongTable<R> copyOf(ObjLong2LongTable<R> source) {
        if (source instanceof ImmutableObjLong2LongTable<?> immutable) {
            return (ObjLong2LongTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjLong2LongHashTable<R> copy = new ObjLong2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjLong2LongTable<>(copy);
    }

    public static <R> ObjLong2LongTable<R> wrap(ObjLong2LongTable<R> target) {
        if (target instanceof ImmutableObjLong2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjLong2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(R row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(R row, long column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(R row, long column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(R row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(R row, long column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(R row, long column, ObjLongToLongFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongLongConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjLong2LongTableCursor<R> cursor() {
        ObjLong2LongTableCursor<R> cursor = delegate.cursor();
        return new ObjLong2LongTableCursor<>() {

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
