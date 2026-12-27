/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjIntByteConsumer;
import com.cleanroommc.vectra.api.function.ObjIntToByteFunction;
import com.cleanroommc.vectra.api.table.objs.ObjInt2ByteTable;
import com.cleanroommc.vectra.api.table.objs.ObjInt2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjInt2ByteHashTable;

public final class ImmutableObjInt2ByteTable<R> implements ObjInt2ByteTable<R>, Immutable {

    private static final ObjInt2ByteTable<?> EMPTY = new ImmutableObjInt2ByteTable<>(new ObjInt2ByteHashTable<>());

    private final ObjInt2ByteTable<R> delegate;

    private ImmutableObjInt2ByteTable(ObjInt2ByteTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2ByteTable<R> of() {
        return (ObjInt2ByteTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjInt2ByteTable<R> copyOf(ObjInt2ByteTable<R> source) {
        if (source instanceof ImmutableObjInt2ByteTable<?> immutable) {
            return (ObjInt2ByteTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjInt2ByteHashTable<R> copy = new ObjInt2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjInt2ByteTable<>(copy);
    }

    public static <R> ObjInt2ByteTable<R> wrap(ObjInt2ByteTable<R> target) {
        if (target instanceof ImmutableObjInt2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjInt2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(R row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(R row, int column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(R row, int column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(R row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(R row, int column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(R row, int column, ObjIntToByteFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjIntByteConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjInt2ByteTableCursor<R> cursor() {
        ObjInt2ByteTableCursor<R> cursor = delegate.cursor();
        return new ObjInt2ByteTableCursor<>() {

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
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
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
