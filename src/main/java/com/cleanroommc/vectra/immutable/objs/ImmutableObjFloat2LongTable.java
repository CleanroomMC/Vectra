/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjFloatLongConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatToLongFunction;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjFloat2LongHashTable;

public final class ImmutableObjFloat2LongTable<R> implements ObjFloat2LongTable<R>, Immutable {

    private static final ObjFloat2LongTable<?> EMPTY = new ImmutableObjFloat2LongTable<>(new ObjFloat2LongHashTable<>());

    private final ObjFloat2LongTable<R> delegate;

    private ImmutableObjFloat2LongTable(ObjFloat2LongTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2LongTable<R> of() {
        return (ObjFloat2LongTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2LongTable<R> copyOf(ObjFloat2LongTable<R> source) {
        if (source instanceof ImmutableObjFloat2LongTable<?> immutable) {
            return (ObjFloat2LongTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjFloat2LongHashTable<R> copy = new ObjFloat2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjFloat2LongTable<>(copy);
    }

    public static <R> ObjFloat2LongTable<R> wrap(ObjFloat2LongTable<R> target) {
        if (target instanceof ImmutableObjFloat2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjFloat2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(R row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(R row, float column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(R row, float column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(R row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(R row, float column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(R row, float column, ObjFloatToLongFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatLongConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjFloat2LongTableCursor<R> cursor() {
        ObjFloat2LongTableCursor<R> cursor = delegate.cursor();
        return new ObjFloat2LongTableCursor<>() {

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
