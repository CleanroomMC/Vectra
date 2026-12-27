/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntDoubleCharConsumer;
import com.cleanroommc.vectra.api.function.IntDoubleToCharFunction;
import com.cleanroommc.vectra.api.table.ints.IntDouble2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntDouble2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntDouble2CharHashTable;

public final class ImmutableIntDouble2CharTable implements IntDouble2CharTable, Immutable {

    private static final IntDouble2CharTable EMPTY = new ImmutableIntDouble2CharTable(new IntDouble2CharHashTable());

    private final IntDouble2CharTable delegate;

    private ImmutableIntDouble2CharTable(IntDouble2CharTable delegate) {
        this.delegate = delegate;
    }

    public static IntDouble2CharTable of() {
        return EMPTY;
    }

    public static IntDouble2CharTable copyOf(IntDouble2CharTable source) {
        if (source instanceof ImmutableIntDouble2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntDouble2CharHashTable copy = new IntDouble2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntDouble2CharTable(copy);
    }

    public static IntDouble2CharTable wrap(IntDouble2CharTable target) {
        if (target instanceof ImmutableIntDouble2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntDouble2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(int row, double column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(int row, double column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, double column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(int row, double column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(int row, double column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(int row, double column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(int row, double column, IntDoubleToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntDoubleCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntDouble2CharTableCursor cursor() {
        IntDouble2CharTableCursor cursor = delegate.cursor();
        return new IntDouble2CharTableCursor() {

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
