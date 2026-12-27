/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongObjFloatConsumer;
import com.cleanroommc.vectra.api.function.LongObjToFloatFunction;
import com.cleanroommc.vectra.api.table.longs.LongObj2FloatTable;
import com.cleanroommc.vectra.api.table.longs.LongObj2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongObj2FloatHashTable;

public final class ImmutableLongObj2FloatTable<C> implements LongObj2FloatTable<C>, Immutable {

    private static final LongObj2FloatTable<?> EMPTY = new ImmutableLongObj2FloatTable<>(new LongObj2FloatHashTable<>());

    private final LongObj2FloatTable<C> delegate;

    private ImmutableLongObj2FloatTable(LongObj2FloatTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2FloatTable<C> of() {
        return (LongObj2FloatTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> LongObj2FloatTable<C> copyOf(LongObj2FloatTable<C> source) {
        if (source instanceof ImmutableLongObj2FloatTable<?> immutable) {
            return (LongObj2FloatTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongObj2FloatHashTable<C> copy = new LongObj2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableLongObj2FloatTable<>(copy);
    }

    public static <C> LongObj2FloatTable<C> wrap(LongObj2FloatTable<C> target) {
        if (target instanceof ImmutableLongObj2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongObj2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(long row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(long row, C column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(long row, C column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(long row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(long row, C column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(long row, C column, LongObjToFloatFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongObjFloatConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public LongObj2FloatTableCursor<C> cursor() {
        LongObj2FloatTableCursor<C> cursor = delegate.cursor();
        return new LongObj2FloatTableCursor<>() {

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
