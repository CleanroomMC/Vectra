/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteObjIntConsumer;
import com.cleanroommc.vectra.api.function.ByteObjToIntFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2IntTable;
import com.cleanroommc.vectra.api.table.bytes.ByteObj2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteObj2IntHashTable;

public final class ImmutableByteObj2IntTable<C> implements ByteObj2IntTable<C>, Immutable {

    private static final ByteObj2IntTable<?> EMPTY = new ImmutableByteObj2IntTable<>(new ByteObj2IntHashTable<>());

    private final ByteObj2IntTable<C> delegate;

    private ImmutableByteObj2IntTable(ByteObj2IntTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2IntTable<C> of() {
        return (ByteObj2IntTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ByteObj2IntTable<C> copyOf(ByteObj2IntTable<C> source) {
        if (source instanceof ImmutableByteObj2IntTable<?> immutable) {
            return (ByteObj2IntTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteObj2IntHashTable<C> copy = new ByteObj2IntHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableByteObj2IntTable<>(copy);
    }

    public static <C> ByteObj2IntTable<C> wrap(ByteObj2IntTable<C> target) {
        if (target instanceof ImmutableByteObj2IntTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteObj2IntTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(byte row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(byte row, C column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(byte row, C column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(byte row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(byte row, C column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(byte row, C column, ByteObjToIntFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteObjIntConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ByteObj2IntTableCursor<C> cursor() {
        ByteObj2IntTableCursor<C> cursor = delegate.cursor();
        return new ByteObj2IntTableCursor<>() {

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
