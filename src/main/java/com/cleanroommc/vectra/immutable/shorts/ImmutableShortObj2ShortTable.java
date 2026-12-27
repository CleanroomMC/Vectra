/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortObjShortConsumer;
import com.cleanroommc.vectra.api.function.ShortObjToShortFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2ShortTable;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2ShortTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortObj2ShortHashTable;

public final class ImmutableShortObj2ShortTable<C> implements ShortObj2ShortTable<C>, Immutable {

    private static final ShortObj2ShortTable<?> EMPTY = new ImmutableShortObj2ShortTable<>(new ShortObj2ShortHashTable<>());

    private final ShortObj2ShortTable<C> delegate;

    private ImmutableShortObj2ShortTable(ShortObj2ShortTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2ShortTable<C> of() {
        return (ShortObj2ShortTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2ShortTable<C> copyOf(ShortObj2ShortTable<C> source) {
        if (source instanceof ImmutableShortObj2ShortTable<?> immutable) {
            return (ShortObj2ShortTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortObj2ShortHashTable<C> copy = new ShortObj2ShortHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortObj2ShortTable<>(copy);
    }

    public static <C> ShortObj2ShortTable<C> wrap(ShortObj2ShortTable<C> target) {
        if (target instanceof ImmutableShortObj2ShortTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortObj2ShortTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public short get(short row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public short getOrDefault(short row, C column, short fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public short put(short row, C column, short value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short remove(short row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short addAndGet(short row, C column, short delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public short computeIfAbsent(short row, C column, ShortObjToShortFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjShortConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortObj2ShortTableCursor<C> cursor() {
        ShortObj2ShortTableCursor<C> cursor = delegate.cursor();
        return new ShortObj2ShortTableCursor<>() {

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
