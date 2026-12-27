/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.objs;

import com.cleanroommc.vectra.api.function.ObjObjCharConsumer;
import com.cleanroommc.vectra.api.function.ToCharBiFunction;
import com.cleanroommc.vectra.api.table.objs.ObjObj2CharTable;
import com.cleanroommc.vectra.api.table.objs.ObjObj2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.objs.ObjObj2CharHashTable;

public final class ImmutableObjObj2CharTable<R, C> implements ObjObj2CharTable<R, C>, Immutable {

    private static final ObjObj2CharTable<?, ?> EMPTY = new ImmutableObjObj2CharTable<>(new ObjObj2CharHashTable<>());

    private final ObjObj2CharTable<R, C> delegate;

    private ImmutableObjObj2CharTable(ObjObj2CharTable<R, C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2CharTable<R, C> of() {
        return (ObjObj2CharTable<R, C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <R, C> ObjObj2CharTable<R, C> copyOf(ObjObj2CharTable<R, C> source) {
        if (source instanceof ImmutableObjObj2CharTable<?, ?> immutable) {
            return (ObjObj2CharTable<R, C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ObjObj2CharHashTable<R, C> copy = new ObjObj2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableObjObj2CharTable<>(copy);
    }

    public static <R, C> ObjObj2CharTable<R, C> wrap(ObjObj2CharTable<R, C> target) {
        if (target instanceof ImmutableObjObj2CharTable<?, ?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableObjObj2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(R row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(R row, C column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(R row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(R row, C column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(R row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(R row, C column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(R row, C column, ToCharBiFunction<? super R, ? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ObjObjCharConsumer<? super R, ? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ObjObj2CharTableCursor<R, C> cursor() {
        ObjObj2CharTableCursor<R, C> cursor = delegate.cursor();
        return new ObjObj2CharTableCursor<>() {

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
