/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortObjLongConsumer;
import com.cleanroommc.vectra.api.function.ShortObjToLongFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2LongTable;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2LongTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortObj2LongHashTable;

public final class ImmutableShortObj2LongTable<C> implements ShortObj2LongTable<C>, Immutable {

    private static final ShortObj2LongTable<?> EMPTY = new ImmutableShortObj2LongTable<>(new ShortObj2LongHashTable<>());

    private final ShortObj2LongTable<C> delegate;

    private ImmutableShortObj2LongTable(ShortObj2LongTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2LongTable<C> of() {
        return (ShortObj2LongTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2LongTable<C> copyOf(ShortObj2LongTable<C> source) {
        if (source instanceof ImmutableShortObj2LongTable<?> immutable) {
            return (ShortObj2LongTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortObj2LongHashTable<C> copy = new ShortObj2LongHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortObj2LongTable<>(copy);
    }

    public static <C> ShortObj2LongTable<C> wrap(ShortObj2LongTable<C> target) {
        if (target instanceof ImmutableShortObj2LongTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortObj2LongTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public long get(short row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public long getOrDefault(short row, C column, long fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public long put(short row, C column, long value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long remove(short row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long addAndGet(short row, C column, long delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public long computeIfAbsent(short row, C column, ShortObjToLongFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjLongConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortObj2LongTableCursor<C> cursor() {
        ShortObj2LongTableCursor<C> cursor = delegate.cursor();
        return new ShortObj2LongTableCursor<>() {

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
            public short row() {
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
