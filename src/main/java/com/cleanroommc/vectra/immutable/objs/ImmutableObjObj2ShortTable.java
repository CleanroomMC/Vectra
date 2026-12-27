/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjObjShortConsumer;
import com.cleanroommc.vectra.api.function.ToShortBiFunction;
import com.cleanroommc.vectra.api.table.objs.ObjObj2ShortTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjObj2ShortHashTable;

public final class ImmutableObjObj2ShortTable<R, C> implements ObjObj2ShortTable<R, C>, Immutable {

    private static final ObjObj2ShortTable<?, ?> EMPTY = new ImmutableObjObj2ShortTable<>(new ObjObj2ShortHashTable<>());

    private final ObjObj2ShortTable<R, C> delegate;

    private ImmutableObjObj2ShortTable(ObjObj2ShortTable<R, C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2ShortTable<R, C> of() {
        return (ObjObj2ShortTable<R, C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2ShortTable<R, C> copyOf(ObjObj2ShortTable<R, C> source) {
        if (source instanceof ImmutableObjObj2ShortTable<?, ?> immutable) {
            return (ObjObj2ShortTable<R, C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjObj2ShortHashTable<R, C> copy = new ObjObj2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjObj2ShortTable<>(copy);
    }

    public static <R, C> ObjObj2ShortTable<R, C> wrap(ObjObj2ShortTable<R, C> target) {
        if (target instanceof ImmutableObjObj2ShortTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjObj2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(R row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(R row, C column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(R row, C column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(R row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(R row, C column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(R row, C column, ToShortBiFunction<? super R, ? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjObjShortConsumer<? super R, ? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjObj2ShortTableCursor<R, C> cursor() {
        ObjObj2ShortTableCursor<R, C> cursor = delegate.cursor();
        return new ObjObj2ShortTableCursor<>() {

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
