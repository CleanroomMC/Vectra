/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjFloatByteConsumer;
import com.cleanroommc.vectra.api.function.ObjFloatToByteFunction;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2ByteTable;
import com.cleanroommc.vectra.api.table.objs.ObjFloat2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjFloat2ByteHashTable;

public final class ImmutableObjFloat2ByteTable<R> implements ObjFloat2ByteTable<R>, Immutable {

    private static final ObjFloat2ByteTable<?> EMPTY = new ImmutableObjFloat2ByteTable<>(new ObjFloat2ByteHashTable<>());

    private final ObjFloat2ByteTable<R> delegate;

    private ImmutableObjFloat2ByteTable(ObjFloat2ByteTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2ByteTable<R> of() {
        return (ObjFloat2ByteTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjFloat2ByteTable<R> copyOf(ObjFloat2ByteTable<R> source) {
        if (source instanceof ImmutableObjFloat2ByteTable<?> immutable) {
            return (ObjFloat2ByteTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjFloat2ByteHashTable<R> copy = new ObjFloat2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjFloat2ByteTable<>(copy);
    }

    public static <R> ObjFloat2ByteTable<R> wrap(ObjFloat2ByteTable<R> target) {
        if (target instanceof ImmutableObjFloat2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjFloat2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(R row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(R row, float column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(R row, float column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(R row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(R row, float column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(R row, float column, ObjFloatToByteFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjFloatByteConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjFloat2ByteTableCursor<R> cursor() {
        ObjFloat2ByteTableCursor<R> cursor = delegate.cursor();
        return new ObjFloat2ByteTableCursor<>() {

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
