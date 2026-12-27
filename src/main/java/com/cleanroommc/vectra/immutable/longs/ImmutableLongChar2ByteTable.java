/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongCharByteConsumer;
import com.cleanroommc.vectra.api.function.LongCharToByteFunction;
import com.cleanroommc.vectra.api.table.longs.LongChar2ByteTable;
import com.cleanroommc.vectra.api.table.longs.LongChar2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongChar2ByteHashTable;

public final class ImmutableLongChar2ByteTable implements LongChar2ByteTable, Immutable {

    private static final LongChar2ByteTable EMPTY = new ImmutableLongChar2ByteTable(new LongChar2ByteHashTable());

    private final LongChar2ByteTable delegate;

    private ImmutableLongChar2ByteTable(LongChar2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static LongChar2ByteTable of() {
        return EMPTY;
    }

    public static LongChar2ByteTable copyOf(LongChar2ByteTable source) {
        if (source instanceof ImmutableLongChar2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongChar2ByteHashTable copy = new LongChar2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongChar2ByteTable(copy);
    }

    public static LongChar2ByteTable wrap(LongChar2ByteTable target) {
        if (target instanceof ImmutableLongChar2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongChar2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(long row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(long row, char column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(long row, char column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long row, char column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long row, char column, LongCharToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongCharByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongChar2ByteTableCursor cursor() {
        LongChar2ByteTableCursor cursor = delegate.cursor();
        return new LongChar2ByteTableCursor() {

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
            public char column() {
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
