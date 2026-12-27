/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteObjBooleanConsumer;
import com.cleanroommc.vectra.api.function.ByteObjToBooleanFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2BooleanTable;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteObj2BooleanHashTable;

public final class ImmutableByteObj2BooleanTable<C> implements ByteObj2BooleanTable<C>, Immutable {

    private static final ByteObj2BooleanTable<?> EMPTY = new ImmutableByteObj2BooleanTable<>(new ByteObj2BooleanHashTable<>());

    private final ByteObj2BooleanTable<C> delegate;

    private ImmutableByteObj2BooleanTable(ByteObj2BooleanTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2BooleanTable<C> of() {
        return (ByteObj2BooleanTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2BooleanTable<C> copyOf(ByteObj2BooleanTable<C> source) {
        if (source instanceof ImmutableByteObj2BooleanTable<?> immutable) {
            return (ByteObj2BooleanTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteObj2BooleanHashTable<C> copy = new ByteObj2BooleanHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteObj2BooleanTable<>(copy);
    }

    public static <C> ByteObj2BooleanTable<C> wrap(ByteObj2BooleanTable<C> target) {
        if (target instanceof ImmutableByteObj2BooleanTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteObj2BooleanTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(byte row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(byte row, C column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(byte row, C column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(byte row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(byte row, C column, ByteObjToBooleanFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjBooleanConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteObj2BooleanTableCursor<C> cursor() {
        ByteObj2BooleanTableCursor<C> cursor = delegate.cursor();
        return new ByteObj2BooleanTableCursor<>() {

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
