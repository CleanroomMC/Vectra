/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.longs;

import com.cleanroommc.vectra.api.function.LongDoubleByteConsumer;
import com.cleanroommc.vectra.api.function.LongDoubleToByteFunction;
import com.cleanroommc.vectra.api.table.longs.LongDouble2ByteTable;
import com.cleanroommc.vectra.api.table.longs.LongDouble2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.longs.LongDouble2ByteHashTable;

public final class ImmutableLongDouble2ByteTable implements LongDouble2ByteTable, Immutable {

    private static final LongDouble2ByteTable EMPTY = new ImmutableLongDouble2ByteTable(new LongDouble2ByteHashTable());

    private final LongDouble2ByteTable delegate;

    private ImmutableLongDouble2ByteTable(LongDouble2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static LongDouble2ByteTable of() {
        return EMPTY;
    }

    public static LongDouble2ByteTable copyOf(LongDouble2ByteTable source) {
        if (source instanceof ImmutableLongDouble2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        LongDouble2ByteHashTable copy = new LongDouble2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableLongDouble2ByteTable(copy);
    }

    public static LongDouble2ByteTable wrap(LongDouble2ByteTable target) {
        if (target instanceof ImmutableLongDouble2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableLongDouble2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(long row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(long row, double column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(long row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(long row, double column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(long row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(long row, double column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(long row, double column, LongDoubleToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(LongDoubleByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public LongDouble2ByteTableCursor cursor() {
        LongDouble2ByteTableCursor cursor = delegate.cursor();
        return new LongDouble2ByteTableCursor() {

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
            public double column() {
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
