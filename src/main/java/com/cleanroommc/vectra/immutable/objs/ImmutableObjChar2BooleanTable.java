/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjCharBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjCharToBooleanFunction;
import com.cleanroommc.vectra.api.table.objs.ObjChar2BooleanTable;
import com.cleanroommc.vectra.api.table.objs.ObjChar2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjChar2BooleanHashTable;

public final class ImmutableObjChar2BooleanTable<R> implements ObjChar2BooleanTable<R>, Immutable {

    private static final ObjChar2BooleanTable<?> EMPTY = new ImmutableObjChar2BooleanTable<>(new ObjChar2BooleanHashTable<>());

    private final ObjChar2BooleanTable<R> delegate;

    private ImmutableObjChar2BooleanTable(ObjChar2BooleanTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2BooleanTable<R> of() {
        return (ObjChar2BooleanTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2BooleanTable<R> copyOf(ObjChar2BooleanTable<R> source) {
        if (source instanceof ImmutableObjChar2BooleanTable<?> immutable) {
            return (ObjChar2BooleanTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjChar2BooleanHashTable<R> copy = new ObjChar2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjChar2BooleanTable<>(copy);
    }

    public static <R> ObjChar2BooleanTable<R> wrap(ObjChar2BooleanTable<R> target) {
        if (target instanceof ImmutableObjChar2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjChar2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(R row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(R row, char column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(R row, char column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(R row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(R row, char column, ObjCharToBooleanFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharBooleanConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjChar2BooleanTableCursor<R> cursor() {
        ObjChar2BooleanTableCursor<R> cursor = delegate.cursor();
        return new ObjChar2BooleanTableCursor<>() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
