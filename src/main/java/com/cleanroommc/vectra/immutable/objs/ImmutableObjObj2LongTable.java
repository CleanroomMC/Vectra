/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjObjLongConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjObj2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjObj2LongHashTable;

import java.util.function.ToLongBiFunction;

public final class ImmutableObjObj2LongTable<R, C> implements ObjObj2LongTable<R, C>, Immutable {

    private static final ObjObj2LongTable<?, ?> EMPTY = new ImmutableObjObj2LongTable<>(new ObjObj2LongHashTable<>());

    private final ObjObj2LongTable<R, C> delegate;

    private ImmutableObjObj2LongTable(ObjObj2LongTable<R, C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2LongTable<R, C> of() {
        return (ObjObj2LongTable<R, C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2LongTable<R, C> copyOf(ObjObj2LongTable<R, C> source) {
        if (source instanceof ImmutableObjObj2LongTable<?, ?> immutable) {
            return (ObjObj2LongTable<R, C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjObj2LongHashTable<R, C> copy = new ObjObj2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjObj2LongTable<>(copy);
    }

    public static <R, C> ObjObj2LongTable<R, C> wrap(ObjObj2LongTable<R, C> target) {
        if (target instanceof ImmutableObjObj2LongTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjObj2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(R row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(R row, C column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(R row, C column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(R row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(R row, C column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(R row, C column, ToLongBiFunction<? super R, ? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjObjLongConsumer<? super R, ? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjObj2LongTableCursor<R, C> cursor() {
        ObjObj2LongTableCursor<R, C> cursor = delegate.cursor();
        return new ObjObj2LongTableCursor<>() {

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
            public C column() {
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
