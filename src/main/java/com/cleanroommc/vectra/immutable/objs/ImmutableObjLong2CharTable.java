/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongCharConsumer;
import com.cleanroommc.vectra.api.function.ObjLongToCharFunction;
import com.cleanroommc.vectra.api.table.objs.ObjLong2CharTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjLong2CharHashTable;

public final class ImmutableObjLong2CharTable<R> implements ObjLong2CharTable<R>, Immutable {

    private static final ObjLong2CharTable<?> EMPTY = new ImmutableObjLong2CharTable<>(new ObjLong2CharHashTable<>());

    private final ObjLong2CharTable<R> delegate;

    private ImmutableObjLong2CharTable(ObjLong2CharTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2CharTable<R> of() {
        return (ObjLong2CharTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2CharTable<R> copyOf(ObjLong2CharTable<R> source) {
        if (source instanceof ImmutableObjLong2CharTable<?> immutable) {
            return (ObjLong2CharTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjLong2CharHashTable<R> copy = new ObjLong2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjLong2CharTable<>(copy);
    }

    public static <R> ObjLong2CharTable<R> wrap(ObjLong2CharTable<R> target) {
        if (target instanceof ImmutableObjLong2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjLong2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(R row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(R row, long column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(R row, long column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(R row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(R row, long column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(R row, long column, ObjLongToCharFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongCharConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjLong2CharTableCursor<R> cursor() {
        ObjLong2CharTableCursor<R> cursor = delegate.cursor();
        return new ObjLong2CharTableCursor<>() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
