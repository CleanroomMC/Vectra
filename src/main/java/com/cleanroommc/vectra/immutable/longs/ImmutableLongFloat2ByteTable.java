/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongFloatByteConsumer;
import com.cleanroommc.vectra.api.function.LongFloatToByteFunction;
import com.cleanroommc.vectra.api.table.longs.LongFloat2ByteTable;
import com.cleanroommc.vectra.api.table.longs.LongFloat2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongFloat2ByteHashTable;

public final class ImmutableLongFloat2ByteTable implements LongFloat2ByteTable, Immutable {

    private static final LongFloat2ByteTable EMPTY = new ImmutableLongFloat2ByteTable(new LongFloat2ByteHashTable());

    private final LongFloat2ByteTable delegate;

    private ImmutableLongFloat2ByteTable(LongFloat2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static LongFloat2ByteTable of() {
        return EMPTY;
    }

    public static LongFloat2ByteTable copyOf(LongFloat2ByteTable source) {
        if (source instanceof ImmutableLongFloat2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongFloat2ByteHashTable copy = new LongFloat2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongFloat2ByteTable(copy);
    }

    public static LongFloat2ByteTable wrap(LongFloat2ByteTable target) {
        if (target instanceof ImmutableLongFloat2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongFloat2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(long row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(long row, float column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(long row, float column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long row, float column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long row, float column, LongFloatToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongFloatByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongFloat2ByteTableCursor cursor() {
        LongFloat2ByteTableCursor cursor = delegate.cursor();
        return new LongFloat2ByteTableCursor() {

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
            public float column() {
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
