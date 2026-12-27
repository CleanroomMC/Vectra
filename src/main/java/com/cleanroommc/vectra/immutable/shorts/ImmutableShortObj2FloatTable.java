/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ShortObjToFloatFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2FloatTable;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortObj2FloatHashTable;

public final class ImmutableShortObj2FloatTable<C> implements ShortObj2FloatTable<C>, Immutable {

    private static final ShortObj2FloatTable<?> EMPTY = new ImmutableShortObj2FloatTable<>(new ShortObj2FloatHashTable<>());

    private final ShortObj2FloatTable<C> delegate;

    private ImmutableShortObj2FloatTable(ShortObj2FloatTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2FloatTable<C> of() {
        return (ShortObj2FloatTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2FloatTable<C> copyOf(ShortObj2FloatTable<C> source) {
        if (source instanceof ImmutableShortObj2FloatTable<?> immutable) {
            return (ShortObj2FloatTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortObj2FloatHashTable<C> copy = new ShortObj2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortObj2FloatTable<>(copy);
    }

    public static <C> ShortObj2FloatTable<C> wrap(ShortObj2FloatTable<C> target) {
        if (target instanceof ImmutableShortObj2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortObj2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(short row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(short row, C column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(short row, C column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(short row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(short row, C column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(short row, C column, ShortObjToFloatFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjFloatConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortObj2FloatTableCursor<C> cursor() {
        ShortObj2FloatTableCursor<C> cursor = delegate.cursor();
        return new ShortObj2FloatTableCursor<>() {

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
            public float value() {
                return cursor.value();
            }

            @Override
            public void value(float value) {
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
