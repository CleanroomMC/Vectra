/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntFloatCharConsumer;
import com.cleanroommc.vectra.api.function.IntFloatToCharFunction;
import com.cleanroommc.vectra.api.table.ints.IntFloat2CharTable;
import com.cleanroommc.vectra.api.table.ints.IntFloat2CharTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntFloat2CharHashTable;

public final class ImmutableIntFloat2CharTable implements IntFloat2CharTable, Immutable {

    private static final IntFloat2CharTable EMPTY = new ImmutableIntFloat2CharTable(new IntFloat2CharHashTable());

    private final IntFloat2CharTable delegate;

    private ImmutableIntFloat2CharTable(IntFloat2CharTable delegate) {
        this.delegate = delegate;
    }

    public static IntFloat2CharTable of() {
        return EMPTY;
    }

    public static IntFloat2CharTable copyOf(IntFloat2CharTable source) {
        if (source instanceof ImmutableIntFloat2CharTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntFloat2CharHashTable copy = new IntFloat2CharHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntFloat2CharTable(copy);
    }

    public static IntFloat2CharTable wrap(IntFloat2CharTable target) {
        if (target instanceof ImmutableIntFloat2CharTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntFloat2CharTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public char get(int row, float column) {
        return delegate.get(row, column);
    }

    @Override
    public char getOrDefault(int row, float column, char fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, float column) {
        return delegate.contains(row, column);
    }

    @Override
    public char put(int row, float column, char value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char remove(int row, float column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char addAndGet(int row, float column, char delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public char computeIfAbsent(int row, float column, IntFloatToCharFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntFloatCharConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntFloat2CharTableCursor cursor() {
        IntFloat2CharTableCursor cursor = delegate.cursor();
        return new IntFloat2CharTableCursor() {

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
