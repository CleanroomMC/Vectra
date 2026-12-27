/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongObjShortConsumer;
import com.cleanroommc.vectra.api.function.LongObjToShortFunction;
import com.cleanroommc.vectra.api.table.longs.LongObj2ShortTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongObj2ShortHashTable;

public final class ImmutableLongObj2ShortTable<C> implements LongObj2ShortTable<C>, Immutable {

    private static final LongObj2ShortTable<?> EMPTY = new ImmutableLongObj2ShortTable<>(new LongObj2ShortHashTable<>());

    private final LongObj2ShortTable<C> delegate;

    private ImmutableLongObj2ShortTable(LongObj2ShortTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2ShortTable<C> of() {
        return (LongObj2ShortTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2ShortTable<C> copyOf(LongObj2ShortTable<C> source) {
        if (source instanceof ImmutableLongObj2ShortTable<?> immutable) {
            return (LongObj2ShortTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongObj2ShortHashTable<C> copy = new LongObj2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongObj2ShortTable<>(copy);
    }

    public static <C> LongObj2ShortTable<C> wrap(LongObj2ShortTable<C> target) {
        if (target instanceof ImmutableLongObj2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongObj2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(long row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(long row, C column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(long row, C column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(long row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(long row, C column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(long row, C column, LongObjToShortFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjShortConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public LongObj2ShortTableCursor<C> cursor() {
        LongObj2ShortTableCursor<C> cursor = delegate.cursor();
        return new LongObj2ShortTableCursor<>() {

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
            public short value() {
                return cursor.value();
            }

            @Override
            public void value(short value) {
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
