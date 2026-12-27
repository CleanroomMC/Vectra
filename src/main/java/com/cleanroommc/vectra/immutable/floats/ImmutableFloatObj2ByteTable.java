/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.floats;

import com.cleanroommc.vectra.api.function.FloatObjByteConsumer;
import com.cleanroommc.vectra.api.function.FloatObjToByteFunction;
import com.cleanroommc.vectra.api.table.floats.FloatObj2ByteTable;
import com.cleanroommc.vectra.api.table.floats.FloatObj2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.floats.FloatObj2ByteHashTable;

public final class ImmutableFloatObj2ByteTable<C> implements FloatObj2ByteTable<C>, Immutable {

    private static final FloatObj2ByteTable<?> EMPTY = new ImmutableFloatObj2ByteTable<>(new FloatObj2ByteHashTable<>());

    private final FloatObj2ByteTable<C> delegate;

    private ImmutableFloatObj2ByteTable(FloatObj2ByteTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2ByteTable<C> of() {
        return (FloatObj2ByteTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> FloatObj2ByteTable<C> copyOf(FloatObj2ByteTable<C> source) {
        if (source instanceof ImmutableFloatObj2ByteTable<?> immutable) {
            return (FloatObj2ByteTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        FloatObj2ByteHashTable<C> copy = new FloatObj2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableFloatObj2ByteTable<>(copy);
    }

    public static <C> FloatObj2ByteTable<C> wrap(FloatObj2ByteTable<C> target) {
        if (target instanceof ImmutableFloatObj2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableFloatObj2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(float row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(float row, C column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(float row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(float row, C column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(float row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(float row, C column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(float row, C column, FloatObjToByteFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(FloatObjByteConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public FloatObj2ByteTableCursor<C> cursor() {
        FloatObj2ByteTableCursor<C> cursor = delegate.cursor();
        return new FloatObj2ByteTableCursor<>() {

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
            public byte value() {
                return cursor.value();
            }

            @Override
            public void value(byte value) {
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
