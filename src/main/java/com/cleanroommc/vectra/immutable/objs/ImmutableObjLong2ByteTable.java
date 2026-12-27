/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjLongByteConsumer;
import com.cleanroommc.vectra.api.function.ObjLongToByteFunction;
import com.cleanroommc.vectra.api.table.objs.ObjLong2ByteTable;
import com.cleanroommc.vectra.api.table.objs.ObjLong2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjLong2ByteHashTable;

public final class ImmutableObjLong2ByteTable<R> implements ObjLong2ByteTable<R>, Immutable {

    private static final ObjLong2ByteTable<?> EMPTY = new ImmutableObjLong2ByteTable<>(new ObjLong2ByteHashTable<>());

    private final ObjLong2ByteTable<R> delegate;

    private ImmutableObjLong2ByteTable(ObjLong2ByteTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2ByteTable<R> of() {
        return (ObjLong2ByteTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjLong2ByteTable<R> copyOf(ObjLong2ByteTable<R> source) {
        if (source instanceof ImmutableObjLong2ByteTable<?> immutable) {
            return (ObjLong2ByteTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjLong2ByteHashTable<R> copy = new ObjLong2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjLong2ByteTable<>(copy);
    }

    public static <R> ObjLong2ByteTable<R> wrap(ObjLong2ByteTable<R> target) {
        if (target instanceof ImmutableObjLong2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjLong2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(R row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(R row, long column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(R row, long column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(R row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(R row, long column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(R row, long column, ObjLongToByteFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjLongByteConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjLong2ByteTableCursor<R> cursor() {
        ObjLong2ByteTableCursor<R> cursor = delegate.cursor();
        return new ObjLong2ByteTableCursor<>() {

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
