/*
 * Copyright (c) 2026 CleanroomMC contributors
 * SPDX-License-Identifier: LGPL-3.0-only
 */

package com.cleanroommc.vectra.immutable.ints;

import com.cleanroommc.vectra.api.function.IntCharBooleanConsumer;
import com.cleanroommc.vectra.api.function.IntCharToBooleanFunction;
import com.cleanroommc.vectra.api.table.ints.IntChar2BooleanTable;
import com.cleanroommc.vectra.api.table.ints.IntChar2BooleanTableCursor;
import com.cleanroommc.vectra.api.trait.Immutable;
import com.cleanroommc.vectra.table.ints.IntChar2BooleanHashTable;

public final class ImmutableIntChar2BooleanTable implements IntChar2BooleanTable, Immutable {

    private static final IntChar2BooleanTable EMPTY = new ImmutableIntChar2BooleanTable(new IntChar2BooleanHashTable());

    private final IntChar2BooleanTable delegate;

    private ImmutableIntChar2BooleanTable(IntChar2BooleanTable delegate) {
        this.delegate = delegate;
    }

    public static IntChar2BooleanTable of() {
        return EMPTY;
    }

    public static IntChar2BooleanTable copyOf(IntChar2BooleanTable source) {
        if (source instanceof ImmutableIntChar2BooleanTable immutable) {
            return immutable;
        }
        if (source.isEmpty()) {
            return of();
        }
        IntChar2BooleanHashTable copy = new IntChar2BooleanHashTable(source.size());
        source.forEach(copy::put);
        return new ImmutableIntChar2BooleanTable(copy);
    }

    public static IntChar2BooleanTable wrap(IntChar2BooleanTable target) {
        if (target instanceof ImmutableIntChar2BooleanTable) {
            return target;
        }
        return target.isEmpty() ? of() : new ImmutableIntChar2BooleanTable(target);
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean get(int row, char column) {
        return delegate.get(row, column);
    }

    @Override
    public boolean getOrDefault(int row, char column, boolean fallback) {
        return delegate.getOrDefault(row, column, fallback);
    }

    @Override
    public boolean contains(int row, char column) {
        return delegate.contains(row, column);
    }

    @Override
    public boolean put(int row, char column, boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean remove(int row, char column) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean computeIfAbsent(int row, char column, IntCharToBooleanFunction mapping) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void forEach(IntCharBooleanConsumer action) {
        delegate.forEach(action);
    }

    @Override
    public IntChar2BooleanTableCursor cursor() {
        IntChar2BooleanTableCursor cursor = delegate.cursor();
        return new IntChar2BooleanTableCursor() {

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
            public boolean value() {
                return cursor.value();
            }

            @Override
            public void value(boolean value) {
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
