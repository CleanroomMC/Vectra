/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongIntConsumer;
import com.cleanroommc.vectra.api.function.ObjLongToIntFunction;
import com.cleanroommc.vectra.api.table.objs.ObjLong2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjLong2IntHashTable;

public final class ImmutableObjLong2IntTable<R> implements ObjLong2IntTable<R>, Immutable {

    private static final ObjLong2IntTable<?> EMPTY = new ImmutableObjLong2IntTable<>(new ObjLong2IntHashTable<>());

    private final ObjLong2IntTable<R> delegate;

    private ImmutableObjLong2IntTable(ObjLong2IntTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2IntTable<R> of() {
        return (ObjLong2IntTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2IntTable<R> copyOf(ObjLong2IntTable<R> source) {
        if (source instanceof ImmutableObjLong2IntTable<?> immutable) {
            return (ObjLong2IntTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjLong2IntHashTable<R> copy = new ObjLong2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjLong2IntTable<>(copy);
    }

    public static <R> ObjLong2IntTable<R> wrap(ObjLong2IntTable<R> target) {
        if (target instanceof ImmutableObjLong2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjLong2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(R row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(R row, long column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(R row, long column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(R row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(R row, long column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(R row, long column, ObjLongToIntFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongIntConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjLong2IntTableCursor<R> cursor() {
        ObjLong2IntTableCursor<R> cursor = delegate.cursor();
        return new ObjLong2IntTableCursor<>() {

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
