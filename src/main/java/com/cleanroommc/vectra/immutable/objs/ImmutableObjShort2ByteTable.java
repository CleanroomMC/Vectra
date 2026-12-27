/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjShortByteConsumer;
import com.cleanroommc.vectra.api.function.ObjShortToByteFunction;
import com.cleanroommc.vectra.api.table.objs.ObjShort2ByteTable;
import com.cleanroommc.vectra.api.table.objs.ObjShort2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjShort2ByteHashTable;

public final class ImmutableObjShort2ByteTable<R> implements ObjShort2ByteTable<R>, Immutable {

    private static final ObjShort2ByteTable<?> EMPTY = new ImmutableObjShort2ByteTable<>(new ObjShort2ByteHashTable<>());

    private final ObjShort2ByteTable<R> delegate;

    private ImmutableObjShort2ByteTable(ObjShort2ByteTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2ByteTable<R> of() {
        return (ObjShort2ByteTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjShort2ByteTable<R> copyOf(ObjShort2ByteTable<R> source) {
        if (source instanceof ImmutableObjShort2ByteTable<?> immutable) {
            return (ObjShort2ByteTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjShort2ByteHashTable<R> copy = new ObjShort2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjShort2ByteTable<>(copy);
    }

    public static <R> ObjShort2ByteTable<R> wrap(ObjShort2ByteTable<R> target) {
        if (target instanceof ImmutableObjShort2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjShort2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(R row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(R row, short column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(R row, short column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(R row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(R row, short column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(R row, short column, ObjShortToByteFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjShortByteConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjShort2ByteTableCursor<R> cursor() {
        ObjShort2ByteTableCursor<R> cursor = delegate.cursor();
        return new ObjShort2ByteTableCursor<>() {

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
