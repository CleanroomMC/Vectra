/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntByteIntConsumer;
import com.cleanroommc.vectra.api.function.IntByteToIntFunction;
import com.cleanroommc.vectra.api.table.ints.IntByte2IntTable;
import com.cleanroommc.vectra.api.table.ints.IntByte2IntTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntByte2IntHashTable;

public final class ImmutableIntByte2IntTable implements IntByte2IntTable, Immutable {

    private static final IntByte2IntTable EMPTY = new ImmutableIntByte2IntTable(new IntByte2IntHashTable());

    private final IntByte2IntTable delegate;

    private ImmutableIntByte2IntTable(IntByte2IntTable delegate) {
        this.delegate = delegate;
    }

    public static IntByte2IntTable of() {
        return EMPTY;
    }

    public static IntByte2IntTable copyOf(IntByte2IntTable source) {
        if (source instanceof ImmutableIntByte2IntTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntByte2IntHashTable copy = new IntByte2IntHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntByte2IntTable(copy);
    }

    public static IntByte2IntTable wrap(IntByte2IntTable target) {
        if (target instanceof ImmutableIntByte2IntTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntByte2IntTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public int get(int row, byte column) {
        return delegate.get(row, column);
    }

    @Override
    public int getOrDefault(int row, byte column, int fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, byte column) {
        return delegate.contains(row, column);
    }

    @Override
    public int put(int row, byte column, int value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int remove(int row, byte column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int addAndGet(int row, byte column, int delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int computeIfAbsent(int row, byte column, IntByteToIntFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntByteIntConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntByte2IntTableCursor cursor() {
        IntByte2IntTableCursor cursor = delegate.cursor();
        return new IntByte2IntTableCursor() {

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
            public int value() {
                return cursor.value();
            }

            @Override
            public void value(int value) {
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
