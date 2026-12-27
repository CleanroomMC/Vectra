/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntIntConsumer;
import com.cleanroommc.vectra.api.function.ObjIntToIntFunction;
import com.cleanroommc.vectra.api.table.objs.ObjInt2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjInt2IntHashTable;

public final class ImmutableObjInt2IntTable<R> implements ObjInt2IntTable<R>, Immutable {

    private static final ObjInt2IntTable<?> EMPTY = new ImmutableObjInt2IntTable<>(new ObjInt2IntHashTable<>());

    private final ObjInt2IntTable<R> delegate;

    private ImmutableObjInt2IntTable(ObjInt2IntTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2IntTable<R> of() {
        return (ObjInt2IntTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2IntTable<R> copyOf(ObjInt2IntTable<R> source) {
        if (source instanceof ImmutableObjInt2IntTable<?> immutable) {
            return (ObjInt2IntTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjInt2IntHashTable<R> copy = new ObjInt2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjInt2IntTable<>(copy);
    }

    public static <R> ObjInt2IntTable<R> wrap(ObjInt2IntTable<R> target) {
        if (target instanceof ImmutableObjInt2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjInt2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(R row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(R row, int column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(R row, int column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(R row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(R row, int column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(R row, int column, ObjIntToIntFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntIntConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjInt2IntTableCursor<R> cursor() {
        ObjInt2IntTableCursor<R> cursor = delegate.cursor();
        return new ObjInt2IntTableCursor<>() {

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
