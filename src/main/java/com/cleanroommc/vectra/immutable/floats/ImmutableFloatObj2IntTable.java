/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatObjIntConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToIntFunction;
import com.cleanroommc.vectra.api.table.floats.FloatObj2IntTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatObj2IntHashTable;

public final class ImmutableFloatObj2IntTable<C> implements FloatObj2IntTable<C>, Immutable {

    private static final FloatObj2IntTable<?> EMPTY = new ImmutableFloatObj2IntTable<>(new FloatObj2IntHashTable<>());

    private final FloatObj2IntTable<C> delegate;

    private ImmutableFloatObj2IntTable(FloatObj2IntTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2IntTable<C> of() {
        return (FloatObj2IntTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2IntTable<C> copyOf(FloatObj2IntTable<C> source) {
        if (source instanceof ImmutableFloatObj2IntTable<?> immutable) {
            return (FloatObj2IntTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatObj2IntHashTable<C> copy = new FloatObj2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatObj2IntTable<>(copy);
    }

    public static <C> FloatObj2IntTable<C> wrap(FloatObj2IntTable<C> target) {
        if (target instanceof ImmutableFloatObj2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatObj2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(float row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(float row, C column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(float row, C column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(float row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(float row, C column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(float row, C column, FloatObjToIntFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjIntConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatObj2IntTableCursor<C> cursor() {
        FloatObj2IntTableCursor<C> cursor = delegate.cursor();
        return new FloatObj2IntTableCursor<>() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
