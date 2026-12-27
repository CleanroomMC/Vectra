/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjByteCharConsumer;
import com.cleanroommc.vectra.api.function.ObjByteToCharFunction;
import com.cleanroommc.vectra.api.table.objs.ObjByte2CharTable;
import com.cleanroommc.vectra.api.table.objs.ObjByte2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjByte2CharHashTable;

public final class ImmutableObjByte2CharTable<R> implements ObjByte2CharTable<R>, Immutable {

    private static final ObjByte2CharTable<?> EMPTY = new ImmutableObjByte2CharTable<>(new ObjByte2CharHashTable<>());

    private final ObjByte2CharTable<R> delegate;

    private ImmutableObjByte2CharTable(ObjByte2CharTable<R> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2CharTable<R> of() {
        return (ObjByte2CharTable<R>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R> ObjByte2CharTable<R> copyOf(ObjByte2CharTable<R> source) {
        if (source instanceof ImmutableObjByte2CharTable<?> immutable) {
            return (ObjByte2CharTable<R>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjByte2CharHashTable<R> copy = new ObjByte2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjByte2CharTable<>(copy);
    }

    public static <R> ObjByte2CharTable<R> wrap(ObjByte2CharTable<R> target) {
        if (target instanceof ImmutableObjByte2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjByte2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(R row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(R row, byte column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(R row, byte column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(R row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(R row, byte column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(R row, byte column, ObjByteToCharFunction<? super R> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjByteCharConsumer<? super R> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjByte2CharTableCursor<R> cursor() {
        ObjByte2CharTableCursor<R> cursor = delegate.cursor();
        return new ObjByte2CharTableCursor<>() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
