/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntCharByteConsumer;
import com.cleanroommc.vectra.api.function.IntCharToByteFunction;
import com.cleanroommc.vectra.api.table.ints.IntChar2ByteTable;
import com.cleanroommc.vectra.api.table.ints.IntChar2ByteTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntChar2ByteHashTable;

public final class ImmutableIntChar2ByteTable implements IntChar2ByteTable, Immutable {

    private static final IntChar2ByteTable EMPTY = new ImmutableIntChar2ByteTable(new IntChar2ByteHashTable());

    private final IntChar2ByteTable delegate;

    private ImmutableIntChar2ByteTable(IntChar2ByteTable delegate) {
        this.delegate = delegate;
    }

    public static IntChar2ByteTable of() {
        return EMPTY;
    }

    public static IntChar2ByteTable copyOf(IntChar2ByteTable source) {
        if (source instanceof ImmutableIntChar2ByteTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntChar2ByteHashTable copy = new IntChar2ByteHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntChar2ByteTable(copy);
    }

    public static IntChar2ByteTable wrap(IntChar2ByteTable target) {
        if (target instanceof ImmutableIntChar2ByteTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntChar2ByteTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public byte get(int row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public byte getOrDefault(int row, char column, byte fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public byte put(int row, char column, byte value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte remove(int row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte addAndGet(int row, char column, byte delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public byte computeIfAbsent(int row, char column, IntCharToByteFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharByteConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntChar2ByteTableCursor cursor() {
        IntChar2ByteTableCursor cursor = delegate.cursor();
        return new IntChar2ByteTableCursor() {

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
            public int row() {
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
