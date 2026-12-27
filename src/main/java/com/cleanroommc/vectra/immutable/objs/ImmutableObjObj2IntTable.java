/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjObjIntConsumer;
import com.cleanroommc.vectra.api.table.objs.ObjObj2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjObj2IntHashTable;

import java.util.function.ToIntBiFunction;

public final class ImmutableObjObj2IntTable<R, C> implements ObjObj2IntTable<R, C>, Immutable {

    private static final ObjObj2IntTable<?, ?> EMPTY = new ImmutableObjObj2IntTable<>(new ObjObj2IntHashTable<>());

    private final ObjObj2IntTable<R, C> delegate;

    private ImmutableObjObj2IntTable(ObjObj2IntTable<R, C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2IntTable<R, C> of() {
        return (ObjObj2IntTable<R, C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2IntTable<R, C> copyOf(ObjObj2IntTable<R, C> source) {
        if (source instanceof ImmutableObjObj2IntTable<?, ?> immutable) {
            return (ObjObj2IntTable<R, C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjObj2IntHashTable<R, C> copy = new ObjObj2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjObj2IntTable<>(copy);
    }

    public static <R, C> ObjObj2IntTable<R, C> wrap(ObjObj2IntTable<R, C> target) {
        if (target instanceof ImmutableObjObj2IntTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjObj2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(R row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(R row, C column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(R row, C column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(R row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(R row, C column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(R row, C column, ToIntBiFunction<? super R, ? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjObjIntConsumer<? super R, ? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjObj2IntTableCursor<R, C> cursor() {
        ObjObj2IntTableCursor<R, C> cursor = delegate.cursor();
        return new ObjObj2IntTableCursor<>() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
