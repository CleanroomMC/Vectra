/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntByteCharConsumer;
import com.cleanroommc.vectra.api.function.IntByteToCharFunction;
import com.cleanroommc.vectra.api.table.ints.IntByte2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntByte2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntByte2CharHashTable;

public final class ImmutableIntByte2CharTable implements IntByte2CharTable, Immutable {

    private static final IntByte2CharTable EMPTY = new ImmutableIntByte2CharTable(new IntByte2CharHashTable());

    private final IntByte2CharTable delegate;

    private ImmutableIntByte2CharTable(IntByte2CharTable delegate) {
        this.delegate = delegate;
    }

    public static IntByte2CharTable of() {
        return EMPTY;
    }

    public static IntByte2CharTable copyOf(IntByte2CharTable source) {
        if (source instanceof ImmutableIntByte2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntByte2CharHashTable copy = new IntByte2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntByte2CharTable(copy);
    }

    public static IntByte2CharTable wrap(IntByte2CharTable target) {
        if (target instanceof ImmutableIntByte2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntByte2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(int row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(int row, byte column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(int row, byte column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(int row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(int row, byte column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(int row, byte column, IntByteToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntByte2CharTableCursor cursor() {
        IntByte2CharTableCursor cursor = delegate.cursor();
        return new IntByte2CharTableCursor() {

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
            public byte column() {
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
