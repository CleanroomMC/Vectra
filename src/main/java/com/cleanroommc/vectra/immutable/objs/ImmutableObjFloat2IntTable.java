/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjFloatIntConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatToIntFunction;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjFloat2IntHashTable;

public final class ImmutableObjFloat2IntTable<R> implements ObjFloat2IntTable<R>, Immutable {

    private static final ObjFloat2IntTable<?> EMPTY = new ImmutableObjFloat2IntTable<>(new ObjFloat2IntHashTable<>());

    private final ObjFloat2IntTable<R> delegate;

    private ImmutableObjFloat2IntTable(ObjFloat2IntTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2IntTable<R> of() {
        return (ObjFloat2IntTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2IntTable<R> copyOf(ObjFloat2IntTable<R> source) {
        if (source instanceof ImmutableObjFloat2IntTable<?> immutable) {
            return (ObjFloat2IntTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjFloat2IntHashTable<R> copy = new ObjFloat2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjFloat2IntTable<>(copy);
    }

    public static <R> ObjFloat2IntTable<R> wrap(ObjFloat2IntTable<R> target) {
        if (target instanceof ImmutableObjFloat2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjFloat2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(R row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(R row, float column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(R row, float column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(R row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(R row, float column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(R row, float column, ObjFloatToIntFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatIntConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjFloat2IntTableCursor<R> cursor() {
        ObjFloat2IntTableCursor<R> cursor = delegate.cursor();
        return new ObjFloat2IntTableCursor<>() {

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
