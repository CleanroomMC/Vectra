/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatObjCharConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToCharFunction;
import com.cleanroommc.vectra.api.table.floats.FloatObj2CharTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatObj2CharHashTable;

public final class ImmutableFloatObj2CharTable<C> implements FloatObj2CharTable<C>, Immutable {

    private static final FloatObj2CharTable<?> EMPTY = new ImmutableFloatObj2CharTable<>(new FloatObj2CharHashTable<>());

    private final FloatObj2CharTable<C> delegate;

    private ImmutableFloatObj2CharTable(FloatObj2CharTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2CharTable<C> of() {
        return (FloatObj2CharTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2CharTable<C> copyOf(FloatObj2CharTable<C> source) {
        if (source instanceof ImmutableFloatObj2CharTable<?> immutable) {
            return (FloatObj2CharTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatObj2CharHashTable<C> copy = new FloatObj2CharHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatObj2CharTable<>(copy);
    }

    public static <C> FloatObj2CharTable<C> wrap(FloatObj2CharTable<C> target) {
        if (target instanceof ImmutableFloatObj2CharTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatObj2CharTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(float row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(float row, C column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(float row, C column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(float row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(float row, C column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(float row, C column, FloatObjToCharFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjCharConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatObj2CharTableCursor<C> cursor() {
        FloatObj2CharTableCursor<C> cursor = delegate.cursor();
        return new FloatObj2CharTableCursor<>() {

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
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
