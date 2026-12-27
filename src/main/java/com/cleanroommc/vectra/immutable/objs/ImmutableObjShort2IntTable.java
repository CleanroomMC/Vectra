/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortIntConsumer;
import com.cleanroommc.vectra.api.function.ObjShortToIntFunction;
import com.cleanroommc.vectra.api.table.objs.ObjShort2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjShort2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjShort2IntHashTable;

public final class ImmutableObjShort2IntTable<R> implements ObjShort2IntTable<R>, Immutable {

    private static final ObjShort2IntTable<?> EMPTY = new ImmutableObjShort2IntTable<>(new ObjShort2IntHashTable<>());

    private final ObjShort2IntTable<R> delegate;

    private ImmutableObjShort2IntTable(ObjShort2IntTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2IntTable<R> of() {
        return (ObjShort2IntTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2IntTable<R> copyOf(ObjShort2IntTable<R> source) {
        if (source instanceof ImmutableObjShort2IntTable<?> immutable) {
            return (ObjShort2IntTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjShort2IntHashTable<R> copy = new ObjShort2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjShort2IntTable<>(copy);
    }

    public static <R> ObjShort2IntTable<R> wrap(ObjShort2IntTable<R> target) {
        if (target instanceof ImmutableObjShort2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjShort2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(R row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(R row, short column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(R row, short column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(R row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(R row, short column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(R row, short column, ObjShortToIntFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortIntConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjShort2IntTableCursor<R> cursor() {
        ObjShort2IntTableCursor<R> cursor = delegate.cursor();
        return new ObjShort2IntTableCursor<>() {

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
