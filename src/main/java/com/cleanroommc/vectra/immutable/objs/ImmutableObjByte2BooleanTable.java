/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjByteBooleanConsumer;
import com.cleanroommc.vectra.api.function.ObjByteToBooleanFunction;
import com.cleanroommc.vectra.api.table.objs.ObjByte2BooleanTable;
import com.cleanroommc.vectra.api.table.objs.ObjByte2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjByte2BooleanHashTable;

public final class ImmutableObjByte2BooleanTable<R> implements ObjByte2BooleanTable<R>, Immutable {

    private static final ObjByte2BooleanTable<?> EMPTY = new ImmutableObjByte2BooleanTable<>(new ObjByte2BooleanHashTable<>());

    private final ObjByte2BooleanTable<R> delegate;

    private ImmutableObjByte2BooleanTable(ObjByte2BooleanTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2BooleanTable<R> of() {
        return (ObjByte2BooleanTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2BooleanTable<R> copyOf(ObjByte2BooleanTable<R> source) {
        if (source instanceof ImmutableObjByte2BooleanTable<?> immutable) {
            return (ObjByte2BooleanTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjByte2BooleanHashTable<R> copy = new ObjByte2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjByte2BooleanTable<>(copy);
    }

    public static <R> ObjByte2BooleanTable<R> wrap(ObjByte2BooleanTable<R> target) {
        if (target instanceof ImmutableObjByte2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjByte2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(R row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(R row, byte column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(R row, byte column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(R row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(R row, byte column, ObjByteToBooleanFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteBooleanConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjByte2BooleanTableCursor<R> cursor() {
        ObjByte2BooleanTableCursor<R> cursor = delegate.cursor();
        return new ObjByte2BooleanTableCursor<>() {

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
            public byte column() {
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
