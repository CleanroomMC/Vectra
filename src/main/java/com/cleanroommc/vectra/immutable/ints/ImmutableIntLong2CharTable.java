/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntLongCharConsumer;
import com.cleanroommc.vectra.api.function.IntLongToCharFunction;
import com.cleanroommc.vectra.api.table.ints.IntLong2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntLong2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntLong2CharHashTable;

public final class ImmutableIntLong2CharTable implements IntLong2CharTable, Immutable {

    private static final IntLong2CharTable EMPTY = new ImmutableIntLong2CharTable(new IntLong2CharHashTable());

    private final IntLong2CharTable delegate;

    private ImmutableIntLong2CharTable(IntLong2CharTable delegate) {
        this.delegate = delegate;
    }

    public static IntLong2CharTable of() {
        return EMPTY;
    }

    public static IntLong2CharTable copyOf(IntLong2CharTable source) {
        if (source instanceof ImmutableIntLong2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntLong2CharHashTable copy = new IntLong2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntLong2CharTable(copy);
    }

    public static IntLong2CharTable wrap(IntLong2CharTable target) {
        if (target instanceof ImmutableIntLong2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntLong2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(int row, long column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(int row, long column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, long column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(int row, long column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(int row, long column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(int row, long column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(int row, long column, IntLongToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntLongCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntLong2CharTableCursor cursor() {
        IntLong2CharTableCursor cursor = delegate.cursor();
        return new IntLong2CharTableCursor() {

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
            public long column() {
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
