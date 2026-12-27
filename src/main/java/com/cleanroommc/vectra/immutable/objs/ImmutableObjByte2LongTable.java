/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjByteLongConsumer;
import com.cleanroommc.vectra.api.function.ObjByteToLongFunction;
import com.cleanroommc.vectra.api.table.objs.ObjByte2LongTable;
import com.cleanroommc.vectra.api.table.objs.ObjByte2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjByte2LongHashTable;

public final class ImmutableObjByte2LongTable<R> implements ObjByte2LongTable<R>, Immutable {

    private static final ObjByte2LongTable<?> EMPTY = new ImmutableObjByte2LongTable<>(new ObjByte2LongHashTable<>());

    private final ObjByte2LongTable<R> delegate;

    private ImmutableObjByte2LongTable(ObjByte2LongTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2LongTable<R> of() {
        return (ObjByte2LongTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2LongTable<R> copyOf(ObjByte2LongTable<R> source) {
        if (source instanceof ImmutableObjByte2LongTable<?> immutable) {
            return (ObjByte2LongTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjByte2LongHashTable<R> copy = new ObjByte2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjByte2LongTable<>(copy);
    }

    public static <R> ObjByte2LongTable<R> wrap(ObjByte2LongTable<R> target) {
        if (target instanceof ImmutableObjByte2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjByte2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(R row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(R row, byte column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(R row, byte column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(R row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(R row, byte column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(R row, byte column, ObjByteToLongFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteLongConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjByte2LongTableCursor<R> cursor() {
        ObjByte2LongTableCursor<R> cursor = delegate.cursor();
        return new ObjByte2LongTableCursor<>() {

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
            public long value() {
                return cursor.value();
            }

            @Override
            public void value(long value) {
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
