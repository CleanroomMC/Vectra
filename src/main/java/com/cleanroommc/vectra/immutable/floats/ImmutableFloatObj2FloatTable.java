/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatObjFloatConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToFloatFunction;
import com.cleanroommc.vectra.api.table.floats.FloatObj2FloatTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatObj2FloatHashTable;

public final class ImmutableFloatObj2FloatTable<C> implements FloatObj2FloatTable<C>, Immutable {

    private static final FloatObj2FloatTable<?> EMPTY = new ImmutableFloatObj2FloatTable<>(new FloatObj2FloatHashTable<>());

    private final FloatObj2FloatTable<C> delegate;

    private ImmutableFloatObj2FloatTable(FloatObj2FloatTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2FloatTable<C> of() {
        return (FloatObj2FloatTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2FloatTable<C> copyOf(FloatObj2FloatTable<C> source) {
        if (source instanceof ImmutableFloatObj2FloatTable<?> immutable) {
            return (FloatObj2FloatTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatObj2FloatHashTable<C> copy = new FloatObj2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatObj2FloatTable<>(copy);
    }

    public static <C> FloatObj2FloatTable<C> wrap(FloatObj2FloatTable<C> target) {
        if (target instanceof ImmutableFloatObj2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatObj2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(float row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(float row, C column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(float row, C column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(float row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(float row, C column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(float row, C column, FloatObjToFloatFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjFloatConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatObj2FloatTableCursor<C> cursor() {
        FloatObj2FloatTableCursor<C> cursor = delegate.cursor();
        return new FloatObj2FloatTableCursor<>() {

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
            public float row() {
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
