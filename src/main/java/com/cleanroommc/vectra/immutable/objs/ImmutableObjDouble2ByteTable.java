/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjDoubleByteConsumer;
import com.cleanroommc.vectra.api.function.ObjDoubleToByteFunction;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2ByteTable;
import com.cleanroommc.vectra.api.table.objs.ObjDouble2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjDouble2ByteHashTable;

public final class ImmutableObjDouble2ByteTable<R> implements ObjDouble2ByteTable<R>, Immutable {

    private static final ObjDouble2ByteTable<?> EMPTY = new ImmutableObjDouble2ByteTable<>(new ObjDouble2ByteHashTable<>());

    private final ObjDouble2ByteTable<R> delegate;

    private ImmutableObjDouble2ByteTable(ObjDouble2ByteTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2ByteTable<R> of() {
        return (ObjDouble2ByteTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjDouble2ByteTable<R> copyOf(ObjDouble2ByteTable<R> source) {
        if (source instanceof ImmutableObjDouble2ByteTable<?> immutable) {
            return (ObjDouble2ByteTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjDouble2ByteHashTable<R> copy = new ObjDouble2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjDouble2ByteTable<>(copy);
    }

    public static <R> ObjDouble2ByteTable<R> wrap(ObjDouble2ByteTable<R> target) {
        if (target instanceof ImmutableObjDouble2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjDouble2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(R row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(R row, double column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(R row, double column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(R row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(R row, double column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(R row, double column, ObjDoubleToByteFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjDoubleByteConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjDouble2ByteTableCursor<R> cursor() {
        ObjDouble2ByteTableCursor<R> cursor = delegate.cursor();
        return new ObjDouble2ByteTableCursor<>() {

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
