/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjCharCharConsumer;
import com.cleanroommc.vectra.api.function.ObjCharToCharFunction;
import com.cleanroommc.vectra.api.table.objs.ObjChar2CharTable;
import com.cleanroommc.vectra.api.table.objs.ObjChar2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjChar2CharHashTable;

public final class ImmutableObjChar2CharTable<R> implements ObjChar2CharTable<R>, Immutable {

    private static final ObjChar2CharTable<?> EMPTY = new ImmutableObjChar2CharTable<>(new ObjChar2CharHashTable<>());

    private final ObjChar2CharTable<R> delegate;

    private ImmutableObjChar2CharTable(ObjChar2CharTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2CharTable<R> of() {
        return (ObjChar2CharTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2CharTable<R> copyOf(ObjChar2CharTable<R> source) {
        if (source instanceof ImmutableObjChar2CharTable<?> immutable) {
            return (ObjChar2CharTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjChar2CharHashTable<R> copy = new ObjChar2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjChar2CharTable<>(copy);
    }

    public static <R> ObjChar2CharTable<R> wrap(ObjChar2CharTable<R> target) {
        if (target instanceof ImmutableObjChar2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjChar2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(R row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(R row, char column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(R row, char column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(R row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(R row, char column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(R row, char column, ObjCharToCharFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharCharConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjChar2CharTableCursor<R> cursor() {
        ObjChar2CharTableCursor<R> cursor = delegate.cursor();
        return new ObjChar2CharTableCursor<>() {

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
