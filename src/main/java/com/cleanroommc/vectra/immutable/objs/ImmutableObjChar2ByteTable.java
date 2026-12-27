/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjCharByteConsumer;
import com.cleanroommc.vectra.api.function.ObjCharToByteFunction;
import com.cleanroommc.vectra.api.table.objs.ObjChar2ByteTable;
import com.cleanroommc.vectra.api.table.objs.ObjChar2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjChar2ByteHashTable;

public final class ImmutableObjChar2ByteTable<R> implements ObjChar2ByteTable<R>, Immutable {

    private static final ObjChar2ByteTable<?> EMPTY = new ImmutableObjChar2ByteTable<>(new ObjChar2ByteHashTable<>());

    private final ObjChar2ByteTable<R> delegate;

    private ImmutableObjChar2ByteTable(ObjChar2ByteTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2ByteTable<R> of() {
        return (ObjChar2ByteTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjChar2ByteTable<R> copyOf(ObjChar2ByteTable<R> source) {
        if (source instanceof ImmutableObjChar2ByteTable<?> immutable) {
            return (ObjChar2ByteTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjChar2ByteHashTable<R> copy = new ObjChar2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjChar2ByteTable<>(copy);
    }

    public static <R> ObjChar2ByteTable<R> wrap(ObjChar2ByteTable<R> target) {
        if (target instanceof ImmutableObjChar2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjChar2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(R row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(R row, char column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(R row, char column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(R row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(R row, char column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(R row, char column, ObjCharToByteFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjCharByteConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjChar2ByteTableCursor<R> cursor() {
        ObjChar2ByteTableCursor<R> cursor = delegate.cursor();
        return new ObjChar2ByteTableCursor<>() {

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
