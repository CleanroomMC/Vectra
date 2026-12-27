/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongObjCharConsumer;
import com.cleanroommc.vectra.api.function.LongObjToCharFunction;
import com.cleanroommc.vectra.api.table.longs.LongObj2CharTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongObj2CharHashTable;

public final class ImmutableLongObj2CharTable<C> implements LongObj2CharTable<C>, Immutable {

    private static final LongObj2CharTable<?> EMPTY = new ImmutableLongObj2CharTable<>(new LongObj2CharHashTable<>());

    private final LongObj2CharTable<C> delegate;

    private ImmutableLongObj2CharTable(LongObj2CharTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2CharTable<C> of() {
        return (LongObj2CharTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2CharTable<C> copyOf(LongObj2CharTable<C> source) {
        if (source instanceof ImmutableLongObj2CharTable<?> immutable) {
            return (LongObj2CharTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongObj2CharHashTable<C> copy = new LongObj2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongObj2CharTable<>(copy);
    }

    public static <C> LongObj2CharTable<C> wrap(LongObj2CharTable<C> target) {
        if (target instanceof ImmutableLongObj2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongObj2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(long row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(long row, C column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(long row, C column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(long row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(long row, C column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(long row, C column, LongObjToCharFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjCharConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public LongObj2CharTableCursor<C> cursor() {
        LongObj2CharTableCursor<C> cursor = delegate.cursor();
        return new LongObj2CharTableCursor<>() {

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
            public long row() {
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
