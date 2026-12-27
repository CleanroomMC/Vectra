/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteFloatCharConsumer;
import com.cleanroommc.vectra.api.function.ByteFloatToCharFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2CharTable;
import com.cleanroommc.vectra.api.table.bytes.ByteFloat2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteFloat2CharHashTable;

public final class ImmutableByteFloat2CharTable implements ByteFloat2CharTable, Immutable {

    private static final ByteFloat2CharTable EMPTY = new ImmutableByteFloat2CharTable(new ByteFloat2CharHashTable());

    private final ByteFloat2CharTable delegate;

    private ImmutableByteFloat2CharTable(ByteFloat2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ByteFloat2CharTable of() {
        return EMPTY;
    }

    public static ByteFloat2CharTable copyOf(ByteFloat2CharTable source) {
        if (source instanceof ImmutableByteFloat2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteFloat2CharHashTable copy = new ByteFloat2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteFloat2CharTable(copy);
    }

    public static ByteFloat2CharTable wrap(ByteFloat2CharTable target) {
        if (target instanceof ImmutableByteFloat2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteFloat2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(byte row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(byte row, float column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(byte row, float column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(byte row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(byte row, float column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(byte row, float column, ByteFloatToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteFloatCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteFloat2CharTableCursor cursor() {
        ByteFloat2CharTableCursor cursor = delegate.cursor();
        return new ByteFloat2CharTableCursor() {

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
            public float column() {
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
