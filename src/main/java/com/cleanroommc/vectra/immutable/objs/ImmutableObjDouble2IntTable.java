/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleIntConsumer;
import com.cleanroommc.vectra.api.function.ObjDoubleToIntFunction;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjDouble2IntHashTable;

public final class ImmutableObjDouble2IntTable<R> implements ObjDouble2IntTable<R>, Immutable {

    private static final ObjDouble2IntTable<?> EMPTY = new ImmutableObjDouble2IntTable<>(new ObjDouble2IntHashTable<>());

    private final ObjDouble2IntTable<R> delegate;

    private ImmutableObjDouble2IntTable(ObjDouble2IntTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2IntTable<R> of() {
        return (ObjDouble2IntTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2IntTable<R> copyOf(ObjDouble2IntTable<R> source) {
        if (source instanceof ImmutableObjDouble2IntTable<?> immutable) {
            return (ObjDouble2IntTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjDouble2IntHashTable<R> copy = new ObjDouble2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjDouble2IntTable<>(copy);
    }

    public static <R> ObjDouble2IntTable<R> wrap(ObjDouble2IntTable<R> target) {
        if (target instanceof ImmutableObjDouble2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjDouble2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(R row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(R row, double column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(R row, double column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(R row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(R row, double column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(R row, double column, ObjDoubleToIntFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleIntConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjDouble2IntTableCursor<R> cursor() {
        ObjDouble2IntTableCursor<R> cursor = delegate.cursor();
        return new ObjDouble2IntTableCursor<>() {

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
