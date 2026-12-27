/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjCharIntConsumer;
import com.cleanroommc.vectra.api.function.ObjCharToIntFunction;
import com.cleanroommc.vectra.api.table.objs.ObjChar2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjChar2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjChar2IntHashTable;

public final class ImmutableObjChar2IntTable<R> implements ObjChar2IntTable<R>, Immutable {

    private static final ObjChar2IntTable<?> EMPTY = new ImmutableObjChar2IntTable<>(new ObjChar2IntHashTable<>());

    private final ObjChar2IntTable<R> delegate;

    private ImmutableObjChar2IntTable(ObjChar2IntTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2IntTable<R> of() {
        return (ObjChar2IntTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2IntTable<R> copyOf(ObjChar2IntTable<R> source) {
        if (source instanceof ImmutableObjChar2IntTable<?> immutable) {
            return (ObjChar2IntTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjChar2IntHashTable<R> copy = new ObjChar2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjChar2IntTable<>(copy);
    }

    public static <R> ObjChar2IntTable<R> wrap(ObjChar2IntTable<R> target) {
        if (target instanceof ImmutableObjChar2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjChar2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(R row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(R row, char column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(R row, char column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(R row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(R row, char column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(R row, char column, ObjCharToIntFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharIntConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjChar2IntTableCursor<R> cursor() {
        ObjChar2IntTableCursor<R> cursor = delegate.cursor();
        return new ObjChar2IntTableCursor<>() {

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
            public char column() {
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
