/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjByteShortConsumer;
import com.cleanroommc.vectra.api.function.ObjByteToShortFunction;
import com.cleanroommc.vectra.api.table.objs.ObjByte2ShortTable;
import com.cleanroommc.vectra.api.table.objs.ObjByte2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjByte2ShortHashTable;

public final class ImmutableObjByte2ShortTable<R> implements ObjByte2ShortTable<R>, Immutable {

    private static final ObjByte2ShortTable<?> EMPTY = new ImmutableObjByte2ShortTable<>(new ObjByte2ShortHashTable<>());

    private final ObjByte2ShortTable<R> delegate;

    private ImmutableObjByte2ShortTable(ObjByte2ShortTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2ShortTable<R> of() {
        return (ObjByte2ShortTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2ShortTable<R> copyOf(ObjByte2ShortTable<R> source) {
        if (source instanceof ImmutableObjByte2ShortTable<?> immutable) {
            return (ObjByte2ShortTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjByte2ShortHashTable<R> copy = new ObjByte2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjByte2ShortTable<>(copy);
    }

    public static <R> ObjByte2ShortTable<R> wrap(ObjByte2ShortTable<R> target) {
        if (target instanceof ImmutableObjByte2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjByte2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(R row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(R row, byte column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(R row, byte column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(R row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(R row, byte column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(R row, byte column, ObjByteToShortFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteShortConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjByte2ShortTableCursor<R> cursor() {
        ObjByte2ShortTableCursor<R> cursor = delegate.cursor();
        return new ObjByte2ShortTableCursor<>() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
