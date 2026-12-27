/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjByteFloatConsumer;
import com.cleanroommc.vectra.api.function.ObjByteToFloatFunction;
import com.cleanroommc.vectra.api.table.objs.ObjByte2FloatTable;
import com.cleanroommc.vectra.api.table.objs.ObjByte2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjByte2FloatHashTable;

public final class ImmutableObjByte2FloatTable<R> implements ObjByte2FloatTable<R>, Immutable {

    private static final ObjByte2FloatTable<?> EMPTY = new ImmutableObjByte2FloatTable<>(new ObjByte2FloatHashTable<>());

    private final ObjByte2FloatTable<R> delegate;

    private ImmutableObjByte2FloatTable(ObjByte2FloatTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2FloatTable<R> of() {
        return (ObjByte2FloatTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2FloatTable<R> copyOf(ObjByte2FloatTable<R> source) {
        if (source instanceof ImmutableObjByte2FloatTable<?> immutable) {
            return (ObjByte2FloatTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjByte2FloatHashTable<R> copy = new ObjByte2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjByte2FloatTable<>(copy);
    }

    public static <R> ObjByte2FloatTable<R> wrap(ObjByte2FloatTable<R> target) {
        if (target instanceof ImmutableObjByte2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjByte2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(R row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(R row, byte column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(R row, byte column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(R row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(R row, byte column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(R row, byte column, ObjByteToFloatFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteFloatConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjByte2FloatTableCursor<R> cursor() {
        ObjByte2FloatTableCursor<R> cursor = delegate.cursor();
        return new ObjByte2FloatTableCursor<>() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
