/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjByteIntConsumer;
import com.cleanroommc.vectra.api.function.ObjByteToIntFunction;
import com.cleanroommc.vectra.api.table.objs.ObjByte2IntTable;
import com.cleanroommc.vectra.api.table.objs.ObjByte2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjByte2IntHashTable;

public final class ImmutableObjByte2IntTable<R> implements ObjByte2IntTable<R>, Immutable {

    private static final ObjByte2IntTable<?> EMPTY = new ImmutableObjByte2IntTable<>(new ObjByte2IntHashTable<>());

    private final ObjByte2IntTable<R> delegate;

    private ImmutableObjByte2IntTable(ObjByte2IntTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2IntTable<R> of() {
        return (ObjByte2IntTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2IntTable<R> copyOf(ObjByte2IntTable<R> source) {
        if (source instanceof ImmutableObjByte2IntTable<?> immutable) {
            return (ObjByte2IntTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjByte2IntHashTable<R> copy = new ObjByte2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjByte2IntTable<>(copy);
    }

    public static <R> ObjByte2IntTable<R> wrap(ObjByte2IntTable<R> target) {
        if (target instanceof ImmutableObjByte2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjByte2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(R row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(R row, byte column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(R row, byte column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(R row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(R row, byte column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(R row, byte column, ObjByteToIntFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteIntConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjByte2IntTableCursor<R> cursor() {
        ObjByte2IntTableCursor<R> cursor = delegate.cursor();
        return new ObjByte2IntTableCursor<>() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
