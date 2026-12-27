/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteShortCharConsumer;
import com.cleanroommc.vectra.api.function.ByteShortToCharFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2CharTable;
import com.cleanroommc.vectra.api.table.bytes.ByteShort2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteShort2CharHashTable;

public final class ImmutableByteShort2CharTable implements ByteShort2CharTable, Immutable {

    private static final ByteShort2CharTable EMPTY = new ImmutableByteShort2CharTable(new ByteShort2CharHashTable());

    private final ByteShort2CharTable delegate;

    private ImmutableByteShort2CharTable(ByteShort2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ByteShort2CharTable of() {
        return EMPTY;
    }

    public static ByteShort2CharTable copyOf(ByteShort2CharTable source) {
        if (source instanceof ImmutableByteShort2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteShort2CharHashTable copy = new ByteShort2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteShort2CharTable(copy);
    }

    public static ByteShort2CharTable wrap(ByteShort2CharTable target) {
        if (target instanceof ImmutableByteShort2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteShort2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(byte row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(byte row, short column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(byte row, short column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(byte row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(byte row, short column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(byte row, short column, ByteShortToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteShortCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteShort2CharTableCursor cursor() {
        ByteShort2CharTableCursor cursor = delegate.cursor();
        return new ByteShort2CharTableCursor() {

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
            public short column() {
                return cursor.column();
            }

            @Override
            public char value() {
                return cursor.value();
            }

            @Override
            public void value(char value) {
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
