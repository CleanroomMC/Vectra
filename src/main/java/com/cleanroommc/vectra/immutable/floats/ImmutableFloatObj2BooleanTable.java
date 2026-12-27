/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToBooleanFunction;
import com.cleanroommc.vectra.api.table.floats.FloatObj2BooleanTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatObj2BooleanHashTable;

public final class ImmutableFloatObj2BooleanTable<C> implements FloatObj2BooleanTable<C>, Immutable {

    private static final FloatObj2BooleanTable<?> EMPTY = new ImmutableFloatObj2BooleanTable<>(new FloatObj2BooleanHashTable<>());

    private final FloatObj2BooleanTable<C> delegate;

    private ImmutableFloatObj2BooleanTable(FloatObj2BooleanTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2BooleanTable<C> of() {
        return (FloatObj2BooleanTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2BooleanTable<C> copyOf(FloatObj2BooleanTable<C> source) {
        if (source instanceof ImmutableFloatObj2BooleanTable<?> immutable) {
            return (FloatObj2BooleanTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatObj2BooleanHashTable<C> copy = new FloatObj2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatObj2BooleanTable<>(copy);
    }

    public static <C> FloatObj2BooleanTable<C> wrap(FloatObj2BooleanTable<C> target) {
        if (target instanceof ImmutableFloatObj2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatObj2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(float row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(float row, C column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(float row, C column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(float row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(float row, C column, FloatObjToBooleanFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjBooleanConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatObj2BooleanTableCursor<C> cursor() {
        FloatObj2BooleanTableCursor<C> cursor = delegate.cursor();
        return new FloatObj2BooleanTableCursor<>() {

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
