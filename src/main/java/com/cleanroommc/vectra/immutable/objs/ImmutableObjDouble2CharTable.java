/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleCharConsumer;
import com.cleanroommc.vectra.api.function.ObjDoubleToCharFunction;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2CharTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjDouble2CharHashTable;

public final class ImmutableObjDouble2CharTable<R> implements ObjDouble2CharTable<R>, Immutable {

    private static final ObjDouble2CharTable<?> EMPTY = new ImmutableObjDouble2CharTable<>(new ObjDouble2CharHashTable<>());

    private final ObjDouble2CharTable<R> delegate;

    private ImmutableObjDouble2CharTable(ObjDouble2CharTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2CharTable<R> of() {
        return (ObjDouble2CharTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2CharTable<R> copyOf(ObjDouble2CharTable<R> source) {
        if (source instanceof ImmutableObjDouble2CharTable<?> immutable) {
            return (ObjDouble2CharTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjDouble2CharHashTable<R> copy = new ObjDouble2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjDouble2CharTable<>(copy);
    }

    public static <R> ObjDouble2CharTable<R> wrap(ObjDouble2CharTable<R> target) {
        if (target instanceof ImmutableObjDouble2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjDouble2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(R row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(R row, double column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(R row, double column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(R row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(R row, double column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(R row, double column, ObjDoubleToCharFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleCharConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjDouble2CharTableCursor<R> cursor() {
        ObjDouble2CharTableCursor<R> cursor = delegate.cursor();
        return new ObjDouble2CharTableCursor<>() {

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
