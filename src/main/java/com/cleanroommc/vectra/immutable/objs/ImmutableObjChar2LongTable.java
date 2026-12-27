/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjCharLongConsumer;
import com.cleanroommc.vectra.api.function.ObjCharToLongFunction;
import com.cleanroommc.vectra.api.table.objs.ObjChar2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjChar2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjChar2LongHashTable;

public final class ImmutableObjChar2LongTable<R> implements ObjChar2LongTable<R>, Immutable {

    private static final ObjChar2LongTable<?> EMPTY = new ImmutableObjChar2LongTable<>(new ObjChar2LongHashTable<>());

    private final ObjChar2LongTable<R> delegate;

    private ImmutableObjChar2LongTable(ObjChar2LongTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2LongTable<R> of() {
        return (ObjChar2LongTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2LongTable<R> copyOf(ObjChar2LongTable<R> source) {
        if (source instanceof ImmutableObjChar2LongTable<?> immutable) {
            return (ObjChar2LongTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjChar2LongHashTable<R> copy = new ObjChar2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjChar2LongTable<>(copy);
    }

    public static <R> ObjChar2LongTable<R> wrap(ObjChar2LongTable<R> target) {
        if (target instanceof ImmutableObjChar2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjChar2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(R row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(R row, char column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(R row, char column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(R row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(R row, char column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(R row, char column, ObjCharToLongFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharLongConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjChar2LongTableCursor<R> cursor() {
        ObjChar2LongTableCursor<R> cursor = delegate.cursor();
        return new ObjChar2LongTableCursor<>() {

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
