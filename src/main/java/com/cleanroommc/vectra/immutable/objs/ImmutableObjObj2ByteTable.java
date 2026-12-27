/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjObjByteConsumer;
import com.cleanroommc.vectra.api.function.ToByteBiFunction;
import com.cleanroommc.vectra.api.table.objs.ObjObj2ByteTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjObj2ByteHashTable;

public final class ImmutableObjObj2ByteTable<R, C> implements ObjObj2ByteTable<R, C>, Immutable {

    private static final ObjObj2ByteTable<?, ?> EMPTY = new ImmutableObjObj2ByteTable<>(new ObjObj2ByteHashTable<>());

    private final ObjObj2ByteTable<R, C> delegate;

    private ImmutableObjObj2ByteTable(ObjObj2ByteTable<R, C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2ByteTable<R, C> of() {
        return (ObjObj2ByteTable<R, C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2ByteTable<R, C> copyOf(ObjObj2ByteTable<R, C> source) {
        if (source instanceof ImmutableObjObj2ByteTable<?, ?> immutable) {
            return (ObjObj2ByteTable<R, C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjObj2ByteHashTable<R, C> copy = new ObjObj2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjObj2ByteTable<>(copy);
    }

    public static <R, C> ObjObj2ByteTable<R, C> wrap(ObjObj2ByteTable<R, C> target) {
        if (target instanceof ImmutableObjObj2ByteTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjObj2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(R row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(R row, C column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(R row, C column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(R row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(R row, C column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(R row, C column, ToByteBiFunction<? super R, ? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjObjByteConsumer<? super R, ? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjObj2ByteTableCursor<R, C> cursor() {
        ObjObj2ByteTableCursor<R, C> cursor = delegate.cursor();
        return new ObjObj2ByteTableCursor<>() {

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
            public C column() {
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
