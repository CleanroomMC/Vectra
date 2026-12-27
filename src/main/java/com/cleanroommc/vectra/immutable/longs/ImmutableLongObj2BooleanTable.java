/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.LongObjToBooleanFunction;
import com.cleanroommc.vectra.api.table.longs.LongObj2BooleanTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongObj2BooleanHashTable;

public final class ImmutableLongObj2BooleanTable<C> implements LongObj2BooleanTable<C>, Immutable {

    private static final LongObj2BooleanTable<?> EMPTY = new ImmutableLongObj2BooleanTable<>(new LongObj2BooleanHashTable<>());

    private final LongObj2BooleanTable<C> delegate;

    private ImmutableLongObj2BooleanTable(LongObj2BooleanTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2BooleanTable<C> of() {
        return (LongObj2BooleanTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2BooleanTable<C> copyOf(LongObj2BooleanTable<C> source) {
        if (source instanceof ImmutableLongObj2BooleanTable<?> immutable) {
            return (LongObj2BooleanTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongObj2BooleanHashTable<C> copy = new LongObj2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongObj2BooleanTable<>(copy);
    }

    public static <C> LongObj2BooleanTable<C> wrap(LongObj2BooleanTable<C> target) {
        if (target instanceof ImmutableLongObj2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongObj2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(long row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(long row, C column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(long row, C column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(long row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(long row, C column, LongObjToBooleanFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjBooleanConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public LongObj2BooleanTableCursor<C> cursor() {
        LongObj2BooleanTableCursor<C> cursor = delegate.cursor();
        return new LongObj2BooleanTableCursor<>() {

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
