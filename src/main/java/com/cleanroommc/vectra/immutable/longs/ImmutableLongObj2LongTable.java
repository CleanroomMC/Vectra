/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongObjLongConsumer;
import com.cleanroommc.vectra.api.function.LongObjToLongFunction;
import com.cleanroommc.vectra.api.table.longs.LongObj2LongTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongObj2LongHashTable;

public final class ImmutableLongObj2LongTable<C> implements LongObj2LongTable<C>, Immutable {

    private static final LongObj2LongTable<?> EMPTY = new ImmutableLongObj2LongTable<>(new LongObj2LongHashTable<>());

    private final LongObj2LongTable<C> delegate;

    private ImmutableLongObj2LongTable(LongObj2LongTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2LongTable<C> of() {
        return (LongObj2LongTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2LongTable<C> copyOf(LongObj2LongTable<C> source) {
        if (source instanceof ImmutableLongObj2LongTable<?> immutable) {
            return (LongObj2LongTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongObj2LongHashTable<C> copy = new LongObj2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongObj2LongTable<>(copy);
    }

    public static <C> LongObj2LongTable<C> wrap(LongObj2LongTable<C> target) {
        if (target instanceof ImmutableLongObj2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongObj2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(long row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(long row, C column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(long row, C column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(long row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(long row, C column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(long row, C column, LongObjToLongFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjLongConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public LongObj2LongTableCursor<C> cursor() {
        LongObj2LongTableCursor<C> cursor = delegate.cursor();
        return new LongObj2LongTableCursor<>() {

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
