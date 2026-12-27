/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleLongConsumer;
import com.cleanroommc.vectra.api.function.ObjDoubleToLongFunction;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjDouble2LongHashTable;

public final class ImmutableObjDouble2LongTable<R> implements ObjDouble2LongTable<R>, Immutable {

    private static final ObjDouble2LongTable<?> EMPTY = new ImmutableObjDouble2LongTable<>(new ObjDouble2LongHashTable<>());

    private final ObjDouble2LongTable<R> delegate;

    private ImmutableObjDouble2LongTable(ObjDouble2LongTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2LongTable<R> of() {
        return (ObjDouble2LongTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2LongTable<R> copyOf(ObjDouble2LongTable<R> source) {
        if (source instanceof ImmutableObjDouble2LongTable<?> immutable) {
            return (ObjDouble2LongTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjDouble2LongHashTable<R> copy = new ObjDouble2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjDouble2LongTable<>(copy);
    }

    public static <R> ObjDouble2LongTable<R> wrap(ObjDouble2LongTable<R> target) {
        if (target instanceof ImmutableObjDouble2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjDouble2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(R row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(R row, double column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(R row, double column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(R row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(R row, double column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(R row, double column, ObjDoubleToLongFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleLongConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjDouble2LongTableCursor<R> cursor() {
        ObjDouble2LongTableCursor<R> cursor = delegate.cursor();
        return new ObjDouble2LongTableCursor<>() {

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
