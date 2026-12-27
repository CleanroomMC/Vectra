/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjFloatCharConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatToCharFunction;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2CharTable;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjFloat2CharHashTable;

public final class ImmutableObjFloat2CharTable<R> implements ObjFloat2CharTable<R>, Immutable {

    private static final ObjFloat2CharTable<?> EMPTY = new ImmutableObjFloat2CharTable<>(new ObjFloat2CharHashTable<>());

    private final ObjFloat2CharTable<R> delegate;

    private ImmutableObjFloat2CharTable(ObjFloat2CharTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2CharTable<R> of() {
        return (ObjFloat2CharTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2CharTable<R> copyOf(ObjFloat2CharTable<R> source) {
        if (source instanceof ImmutableObjFloat2CharTable<?> immutable) {
            return (ObjFloat2CharTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjFloat2CharHashTable<R> copy = new ObjFloat2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjFloat2CharTable<>(copy);
    }

    public static <R> ObjFloat2CharTable<R> wrap(ObjFloat2CharTable<R> target) {
        if (target instanceof ImmutableObjFloat2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjFloat2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(R row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(R row, float column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(R row, float column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(R row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(R row, float column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(R row, float column, ObjFloatToCharFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatCharConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjFloat2CharTableCursor<R> cursor() {
        ObjFloat2CharTableCursor<R> cursor = delegate.cursor();
        return new ObjFloat2CharTableCursor<>() {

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
