/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.shorts;

import com.cleanroommc.vectra.api.function.ShortObjByteConsumer;
import com.cleanroommc.vectra.api.function.ShortObjToByteFunction;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2ByteTable;
import com.cleanroommc.vectra.api.table.shorts.ShortObj2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.shorts.ShortObj2ByteHashTable;

public final class ImmutableShortObj2ByteTable<C> implements ShortObj2ByteTable<C>, Immutable {

    private static final ShortObj2ByteTable<?> EMPTY = new ImmutableShortObj2ByteTable<>(new ShortObj2ByteHashTable<>());

    private final ShortObj2ByteTable<C> delegate;

    private ImmutableShortObj2ByteTable(ShortObj2ByteTable<C> delegate) {
        this.delegate = delegate;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2ByteTable<C> of() {
        return (ShortObj2ByteTable<C>) EMPTY;
    }

    @SuppressWarnings("unchecked")
    public static <C> ShortObj2ByteTable<C> copyOf(ShortObj2ByteTable<C> source) {
        if (source instanceof ImmutableShortObj2ByteTable<?> immutable) {
            return (ShortObj2ByteTable<C>) immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ShortObj2ByteHashTable<C> copy = new ShortObj2ByteHashTable<>(source.size());
        source.forEach(copy::put);
        return new ImmutableShortObj2ByteTable<>(copy);
    }

    public static <C> ShortObj2ByteTable<C> wrap(ShortObj2ByteTable<C> target) {
        if (target instanceof ImmutableShortObj2ByteTable<?>) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableShortObj2ByteTable<>(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(short row, C column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(short row, C column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(short row, C column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(short row, C column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(short row, C column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(short row, C column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(short row, C column, ShortObjToByteFunction<? super C> mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ShortObjByteConsumer<? super C> action) {
        delegate.forEach(action);
    }

    @Override
    public ShortObj2ByteTableCursor<C> cursor() {
        ShortObj2ByteTableCursor<C> cursor = delegate.cursor();
        return new ShortObj2ByteTableCursor<>() {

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
