/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntCharConsumer;
import com.cleanroommc.vectra.api.function.ObjIntToCharFunction;
import com.cleanroommc.vectra.api.table.objs.ObjInt2CharTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjInt2CharHashTable;

public final class ImmutableObjInt2CharTable<R> implements ObjInt2CharTable<R>, Immutable {

    private static final ObjInt2CharTable<?> EMPTY = new ImmutableObjInt2CharTable<>(new ObjInt2CharHashTable<>());

    private final ObjInt2CharTable<R> delegate;

    private ImmutableObjInt2CharTable(ObjInt2CharTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2CharTable<R> of() {
        return (ObjInt2CharTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2CharTable<R> copyOf(ObjInt2CharTable<R> source) {
        if (source instanceof ImmutableObjInt2CharTable<?> immutable) {
            return (ObjInt2CharTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjInt2CharHashTable<R> copy = new ObjInt2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjInt2CharTable<>(copy);
    }

    public static <R> ObjInt2CharTable<R> wrap(ObjInt2CharTable<R> target) {
        if (target instanceof ImmutableObjInt2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjInt2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(R row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(R row, int column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(R row, int column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(R row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(R row, int column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(R row, int column, ObjIntToCharFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntCharConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjInt2CharTableCursor<R> cursor() {
        ObjInt2CharTableCursor<R> cursor = delegate.cursor();
        return new ObjInt2CharTableCursor<>() {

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
