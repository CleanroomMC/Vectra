/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.bytes;

import com.cleanroommc.vectra.api.function.ByteDoubleCharConsumer;
import com.cleanroommc.vectra.api.function.ByteDoubleToCharFunction;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2CharTable;
import com.cleanroommc.vectra.api.table.bytes.ByteDouble2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.bytes.ByteDouble2CharHashTable;

public final class ImmutableByteDouble2CharTable implements ByteDouble2CharTable, Immutable {

    private static final ByteDouble2CharTable EMPTY = new ImmutableByteDouble2CharTable(new ByteDouble2CharHashTable());

    private final ByteDouble2CharTable delegate;

    private ImmutableByteDouble2CharTable(ByteDouble2CharTable delegate) {
        this.delegate = delegate;
    }

    public static ByteDouble2CharTable of() {
        return EMPTY;
    }

    public static ByteDouble2CharTable copyOf(ByteDouble2CharTable source) {
        if (source instanceof ImmutableByteDouble2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        ByteDouble2CharHashTable copy = new ByteDouble2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableByteDouble2CharTable(copy);
    }

    public static ByteDouble2CharTable wrap(ByteDouble2CharTable target) {
        if (target instanceof ImmutableByteDouble2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableByteDouble2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(byte row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(byte row, double column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(byte row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(byte row, double column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(byte row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(byte row, double column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(byte row, double column, ByteDoubleToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(ByteDoubleCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public ByteDouble2CharTableCursor cursor() {
        ByteDouble2CharTableCursor cursor = delegate.cursor();
        return new ByteDouble2CharTableCursor() {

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
            public double column() {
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
