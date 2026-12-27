/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ShortObjToBooleanFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2BooleanTable;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortObj2BooleanHashTable;

public final class ImmutableShortObj2BooleanTable<C> implements ShortObj2BooleanTable<C>, Immutable {

    private static final ShortObj2BooleanTable<?> EMPTY = new ImmutableShortObj2BooleanTable<>(new ShortObj2BooleanHashTable<>());

    private final ShortObj2BooleanTable<C> delegate;

    private ImmutableShortObj2BooleanTable(ShortObj2BooleanTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2BooleanTable<C> of() {
        return (ShortObj2BooleanTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2BooleanTable<C> copyOf(ShortObj2BooleanTable<C> source) {
        if (source instanceof ImmutableShortObj2BooleanTable<?> immutable) {
            return (ShortObj2BooleanTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortObj2BooleanHashTable<C> copy = new ShortObj2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortObj2BooleanTable<>(copy);
    }

    public static <C> ShortObj2BooleanTable<C> wrap(ShortObj2BooleanTable<C> target) {
        if (target instanceof ImmutableShortObj2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortObj2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(short row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(short row, C column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(short row, C column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(short row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(short row, C column, ShortObjToBooleanFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjBooleanConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortObj2BooleanTableCursor<C> cursor() {
        ShortObj2BooleanTableCursor<C> cursor = delegate.cursor();
        return new ShortObj2BooleanTableCursor<>() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
