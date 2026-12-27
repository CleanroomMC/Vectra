/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteIntCharConsumer;
import com.cleanroommc.vectra.api.function.ByteIntToCharFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2CharTable;
import com.cleanroommc.vectra.api.table.bytes.ByteInt2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteInt2CharHashTable;

public final class ImmutableByteInt2CharTable implements ByteInt2CharTable, Immutable {

    private static final ByteInt2CharTable EMPTY = new ImmutableByteInt2CharTable(new ByteInt2CharHashTable());

    private final ByteInt2CharTable delegate;

    private ImmutableByteInt2CharTable(ByteInt2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ByteInt2CharTable of() {
        return EMPTY;
    }

    public static ByteInt2CharTable copyOf(ByteInt2CharTable source) {
        if (source instanceof ImmutableByteInt2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteInt2CharHashTable copy = new ByteInt2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteInt2CharTable(copy);
    }

    public static ByteInt2CharTable wrap(ByteInt2CharTable target) {
        if (target instanceof ImmutableByteInt2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteInt2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(byte row, int column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(byte row, int column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, int column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(byte row, int column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(byte row, int column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(byte row, int column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(byte row, int column, ByteIntToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteIntCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteInt2CharTableCursor cursor() {
        ByteInt2CharTableCursor cursor = delegate.cursor();
        return new ByteInt2CharTableCursor() {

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
            public int column() {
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
