/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortCharConsumer;
import com.cleanroommc.vectra.api.function.ObjShortToCharFunction;
import com.cleanroommc.vectra.api.table.objs.ObjShort2CharTable;
import com.cleanroommc.vectra.api.table.objs.ObjShort2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjShort2CharHashTable;

public final class ImmutableObjShort2CharTable<R> implements ObjShort2CharTable<R>, Immutable {

    private static final ObjShort2CharTable<?> EMPTY = new ImmutableObjShort2CharTable<>(new ObjShort2CharHashTable<>());

    private final ObjShort2CharTable<R> delegate;

    private ImmutableObjShort2CharTable(ObjShort2CharTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2CharTable<R> of() {
        return (ObjShort2CharTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2CharTable<R> copyOf(ObjShort2CharTable<R> source) {
        if (source instanceof ImmutableObjShort2CharTable<?> immutable) {
            return (ObjShort2CharTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjShort2CharHashTable<R> copy = new ObjShort2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjShort2CharTable<>(copy);
    }

    public static <R> ObjShort2CharTable<R> wrap(ObjShort2CharTable<R> target) {
        if (target instanceof ImmutableObjShort2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjShort2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(R row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(R row, short column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(R row, short column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(R row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(R row, short column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(R row, short column, ObjShortToCharFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortCharConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjShort2CharTableCursor<R> cursor() {
        ObjShort2CharTableCursor<R> cursor = delegate.cursor();
        return new ObjShort2CharTableCursor<>() {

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
