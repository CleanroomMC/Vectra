/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntCharCharConsumer;
import com.cleanroommc.vectra.api.function.IntCharToCharFunction;
import com.cleanroommc.vectra.api.table.ints.IntChar2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntChar2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntChar2CharHashTable;

public final class ImmutableIntChar2CharTable implements IntChar2CharTable, Immutable {

    private static final IntChar2CharTable EMPTY = new ImmutableIntChar2CharTable(new IntChar2CharHashTable());

    private final IntChar2CharTable delegate;

    private ImmutableIntChar2CharTable(IntChar2CharTable delegate) {
        this.delegate = delegate;
    }

    public static IntChar2CharTable of() {
        return EMPTY;
    }

    public static IntChar2CharTable copyOf(IntChar2CharTable source) {
        if (source instanceof ImmutableIntChar2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntChar2CharHashTable copy = new IntChar2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntChar2CharTable(copy);
    }

    public static IntChar2CharTable wrap(IntChar2CharTable target) {
        if (target instanceof ImmutableIntChar2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntChar2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(int row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(int row, char column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(int row, char column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(int row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(int row, char column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(int row, char column, IntCharToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntChar2CharTableCursor cursor() {
        IntChar2CharTableCursor cursor = delegate.cursor();
        return new IntChar2CharTableCursor() {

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
