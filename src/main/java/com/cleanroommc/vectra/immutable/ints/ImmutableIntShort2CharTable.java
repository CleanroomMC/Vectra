/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntShortCharConsumer;
import com.cleanroommc.vectra.api.function.IntShortToCharFunction;
import com.cleanroommc.vectra.api.table.ints.IntShort2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntShort2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntShort2CharHashTable;

public final class ImmutableIntShort2CharTable implements IntShort2CharTable, Immutable {

    private static final IntShort2CharTable EMPTY = new ImmutableIntShort2CharTable(new IntShort2CharHashTable());

    private final IntShort2CharTable delegate;

    private ImmutableIntShort2CharTable(IntShort2CharTable delegate) {
        this.delegate = delegate;
    }

    public static IntShort2CharTable of() {
        return EMPTY;
    }

    public static IntShort2CharTable copyOf(IntShort2CharTable source) {
        if (source instanceof ImmutableIntShort2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntShort2CharHashTable copy = new IntShort2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntShort2CharTable(copy);
    }

    public static IntShort2CharTable wrap(IntShort2CharTable target) {
        if (target instanceof ImmutableIntShort2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntShort2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(int row, short column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(int row, short column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, short column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(int row, short column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(int row, short column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(int row, short column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(int row, short column, IntShortToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntShortCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntShort2CharTableCursor cursor() {
        IntShort2CharTableCursor cursor = delegate.cursor();
        return new IntShort2CharTableCursor() {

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
