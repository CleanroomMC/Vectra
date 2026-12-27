/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongShortByteConsumer;
import com.cleanroommc.vectra.api.function.LongShortToByteFunction;
import com.cleanroommc.vectra.api.table.longs.LongShort2ByteTable;
import com.cleanroommc.vectra.api.table.longs.LongShort2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongShort2ByteHashTable;

public final class ImmutableLongShort2ByteTable implements LongShort2ByteTable, Immutable {

    private static final LongShort2ByteTable EMPTY = new ImmutableLongShort2ByteTable(new LongShort2ByteHashTable());

    private final LongShort2ByteTable delegate;

    private ImmutableLongShort2ByteTable(LongShort2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static LongShort2ByteTable of() {
        return EMPTY;
    }

    public static LongShort2ByteTable copyOf(LongShort2ByteTable source) {
        if (source instanceof ImmutableLongShort2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongShort2ByteHashTable copy = new LongShort2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongShort2ByteTable(copy);
    }

    public static LongShort2ByteTable wrap(LongShort2ByteTable target) {
        if (target instanceof ImmutableLongShort2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongShort2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(long row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(long row, short column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(long row, short column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long row, short column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long row, short column, LongShortToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongShortByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongShort2ByteTableCursor cursor() {
        LongShort2ByteTableCursor cursor = delegate.cursor();
        return new LongShort2ByteTableCursor() {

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
            public short column() {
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
