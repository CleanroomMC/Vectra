/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortLongConsumer;
import com.cleanroommc.vectra.api.function.ObjShortToLongFunction;
import com.cleanroommc.vectra.api.table.objs.ObjShort2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjShort2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjShort2LongHashTable;

public final class ImmutableObjShort2LongTable<R> implements ObjShort2LongTable<R>, Immutable {

    private static final ObjShort2LongTable<?> EMPTY = new ImmutableObjShort2LongTable<>(new ObjShort2LongHashTable<>());

    private final ObjShort2LongTable<R> delegate;

    private ImmutableObjShort2LongTable(ObjShort2LongTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2LongTable<R> of() {
        return (ObjShort2LongTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2LongTable<R> copyOf(ObjShort2LongTable<R> source) {
        if (source instanceof ImmutableObjShort2LongTable<?> immutable) {
            return (ObjShort2LongTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjShort2LongHashTable<R> copy = new ObjShort2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjShort2LongTable<>(copy);
    }

    public static <R> ObjShort2LongTable<R> wrap(ObjShort2LongTable<R> target) {
        if (target instanceof ImmutableObjShort2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjShort2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(R row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(R row, short column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(R row, short column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(R row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(R row, short column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(R row, short column, ObjShortToLongFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortLongConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjShort2LongTableCursor<R> cursor() {
        ObjShort2LongTableCursor<R> cursor = delegate.cursor();
        return new ObjShort2LongTableCursor<>() {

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
