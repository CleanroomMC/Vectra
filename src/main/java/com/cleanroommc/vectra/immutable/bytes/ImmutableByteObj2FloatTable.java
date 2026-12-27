/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteObjFloatConsumer;
import com.cleanroommc.vectra.api.function.ByteObjToFloatFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2FloatTable;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2FloatTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteObj2FloatHashTable;

public final class ImmutableByteObj2FloatTable<C> implements ByteObj2FloatTable<C>, Immutable {

    private static final ByteObj2FloatTable<?> EMPTY = new ImmutableByteObj2FloatTable<>(new ByteObj2FloatHashTable<>());

    private final ByteObj2FloatTable<C> delegate;

    private ImmutableByteObj2FloatTable(ByteObj2FloatTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2FloatTable<C> of() {
        return (ByteObj2FloatTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2FloatTable<C> copyOf(ByteObj2FloatTable<C> source) {
        if (source instanceof ImmutableByteObj2FloatTable<?> immutable) {
            return (ByteObj2FloatTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteObj2FloatHashTable<C> copy = new ByteObj2FloatHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteObj2FloatTable<>(copy);
    }

    public static <C> ByteObj2FloatTable<C> wrap(ByteObj2FloatTable<C> target) {
        if (target instanceof ImmutableByteObj2FloatTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteObj2FloatTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public float get(byte row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public float getOrDefault(byte row, C column, float fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public float put(byte row, C column, float value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float remove(byte row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float addAndGet(byte row, C column, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public float computeIfAbsent(byte row, C column, ByteObjToFloatFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjFloatConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteObj2FloatTableCursor<C> cursor() {
        ByteObj2FloatTableCursor<C> cursor = delegate.cursor();
        return new ByteObj2FloatTableCursor<>() {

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
            public byte row() {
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
