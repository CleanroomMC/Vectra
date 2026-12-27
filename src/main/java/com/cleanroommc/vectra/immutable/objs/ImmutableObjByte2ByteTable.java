/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjByteByteConsumer;
import com.cleanroommc.vectra.api.function.ObjByteToByteFunction;
import com.cleanroommc.vectra.api.table.objs.ObjByte2ByteTable;
import com.cleanroommc.vectra.api.table.objs.ObjByte2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjByte2ByteHashTable;

public final class ImmutableObjByte2ByteTable<R> implements ObjByte2ByteTable<R>, Immutable {

    private static final ObjByte2ByteTable<?> EMPTY = new ImmutableObjByte2ByteTable<>(new ObjByte2ByteHashTable<>());

    private final ObjByte2ByteTable<R> delegate;

    private ImmutableObjByte2ByteTable(ObjByte2ByteTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2ByteTable<R> of() {
        return (ObjByte2ByteTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2ByteTable<R> copyOf(ObjByte2ByteTable<R> source) {
        if (source instanceof ImmutableObjByte2ByteTable<?> immutable) {
            return (ObjByte2ByteTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjByte2ByteHashTable<R> copy = new ObjByte2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjByte2ByteTable<>(copy);
    }

    public static <R> ObjByte2ByteTable<R> wrap(ObjByte2ByteTable<R> target) {
        if (target instanceof ImmutableObjByte2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjByte2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(R row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(R row, byte column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(R row, byte column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(R row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(R row, byte column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(R row, byte column, ObjByteToByteFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteByteConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjByte2ByteTableCursor<R> cursor() {
        ObjByte2ByteTableCursor<R> cursor = delegate.cursor();
        return new ObjByte2ByteTableCursor<>() {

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
